package com.pi.api;

import java.util.*;

public class SimpleToxicityDetector {
    
    // Liste de mots toxiques (français et anglais)
    private static final Set<String> TOXIC_WORDS = new HashSet<>(Arrays.asList(
        // Français
        "pute", "connard", "salope", "merde", "putain", "con", "idiot", "imbécile",
        "crétin", "débile", "abruti", "enculé", "fils de pute", "ta gueule",
        "ferme ta gueule", "va te faire", "nique", "chier", "bordel",
        
        // Anglais
        "stupid", "idiot", "hate", "kill", "die", "fuck", "shit", "bitch",
        "asshole", "bastard", "damn", "hell", "crap", "dumb", "moron",
        "loser", "ugly", "fat", "worthless", "pathetic"
    ));
    
    public static class ToxicityResult {
        private final boolean isToxic;
        private final double toxicityScore;
        private final String detectedWord;
        private final int wordCount;
        
        public ToxicityResult(boolean isToxic, double toxicityScore, String detectedWord, int wordCount) {
            this.isToxic = isToxic;
            this.toxicityScore = toxicityScore;
            this.detectedWord = detectedWord;
            this.wordCount = wordCount;
        }
        
        public boolean isToxic() {
            return isToxic;
        }
        
        public double getToxicityScore() {
            return toxicityScore;
        }
        
        public String getDetectedWord() {
            return detectedWord;
        }
        
        public int getWordCount() {
            return wordCount;
        }
    }
    
    public static ToxicityResult analyze(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new ToxicityResult(false, 0.0, "", 0);
        }
        
        String lowerText = text.toLowerCase();
        List<String> detectedWords = new ArrayList<>();
        
        // Vérifier chaque mot toxique
        for (String toxicWord : TOXIC_WORDS) {
            if (lowerText.contains(toxicWord.toLowerCase())) {
                detectedWords.add(toxicWord);
            }
        }
        
        if (detectedWords.isEmpty()) {
            return new ToxicityResult(false, 0.0, "", 0);
        }
        
        // Calculer un score de toxicité basé sur le nombre de mots toxiques
        // Plus il y a de mots toxiques, plus le score est élevé
        double score = Math.min(0.5 + (detectedWords.size() * 0.2), 1.0);
        
        String detectedWord = String.join(", ", detectedWords);
        
        return new ToxicityResult(true, score, detectedWord, detectedWords.size());
    }
}
