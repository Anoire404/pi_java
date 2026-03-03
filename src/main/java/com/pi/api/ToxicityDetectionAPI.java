package com.pi.api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class ToxicityDetectionAPI {
    
    private static final String API_URL = "https://api-inference.huggingface.co/models/facebook/roberta-hate-speech-dynabench-r4-target";
    private static final String API_KEY = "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";
    
    private final HttpClient httpClient;
    
    public ToxicityDetectionAPI() {
        this.httpClient = HttpClient.newBuilder().build();
    }
    
    public ToxicityResult analyzeToxicity(String text) throws IOException, InterruptedException {
        String jsonPayload = "{\"inputs\": \"" + escapeJson(text) + "\"}";
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Authorization", "Bearer " + API_KEY)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload, StandardCharsets.UTF_8))
                .build();
        
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            return parseResponse(response.body());
        }
        
        throw new IOException("API Error: " + response.statusCode());
    }
    
    private ToxicityResult parseResponse(String jsonResponse) {
        // Parse simple du JSON pour le modèle roberta-hate-speech
        ToxicityResult result = new ToxicityResult();
        
        try {
            // Le modèle retourne un tableau avec des labels: "hate" ou "nothate"
            // Format: [[{"label":"hate","score":0.95},{"label":"nothate","score":0.05}]]
            
            Map<String, Double> scores = new HashMap<>();
            
            // Chercher le score pour "hate"
            int hateIndex = jsonResponse.indexOf("\"hate\"");
            if (hateIndex != -1) {
                // Trouver le score associé
                int scoreIndex = jsonResponse.indexOf("\"score\"", hateIndex);
                if (scoreIndex != -1) {
                    int colonIndex = jsonResponse.indexOf(":", scoreIndex);
                    int commaOrBraceIndex = Math.min(
                        jsonResponse.indexOf(",", colonIndex) != -1 ? jsonResponse.indexOf(",", colonIndex) : Integer.MAX_VALUE,
                        jsonResponse.indexOf("}", colonIndex) != -1 ? jsonResponse.indexOf("}", colonIndex) : Integer.MAX_VALUE
                    );
                    
                    String scoreStr = jsonResponse.substring(colonIndex + 1, commaOrBraceIndex).trim();
                    double hateScore = Double.parseDouble(scoreStr);
                    scores.put("hate", hateScore);
                    scores.put("toxic", hateScore); // Alias pour compatibilité
                }
            }
            
            result.setScores(scores);
            result.calculateMaxToxicity();
            
        } catch (Exception e) {
            System.err.println("Erreur parsing réponse: " + e.getMessage());
            result.setMaxToxicity(0.0);
            result.setMaxToxicityLabel("unknown");
        }
        
        return result;
    }
    
    private String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
    
    public static class ToxicityResult {
        private Map<String, Double> scores = new HashMap<>();
        private double maxToxicity = 0.0;
        private String maxToxicityLabel = "";
        
        public Map<String, Double> getScores() {
            return scores;
        }
        
        public void setScores(Map<String, Double> scores) {
            this.scores = scores;
        }
        
        public double getMaxToxicity() {
            return maxToxicity;
        }
        
        public void setMaxToxicity(double maxToxicity) {
            this.maxToxicity = maxToxicity;
        }
        
        public String getMaxToxicityLabel() {
            return maxToxicityLabel;
        }
        
        public void setMaxToxicityLabel(String label) {
            this.maxToxicityLabel = label;
        }
        
        public void calculateMaxToxicity() {
            maxToxicity = 0.0;
            maxToxicityLabel = "clean";
            
            for (Map.Entry<String, Double> entry : scores.entrySet()) {
                if (entry.getValue() > maxToxicity) {
                    maxToxicity = entry.getValue();
                    maxToxicityLabel = entry.getKey();
                }
            }
        }
        
        public boolean isToxic(double threshold) {
            return maxToxicity >= threshold;
        }
    }
}
