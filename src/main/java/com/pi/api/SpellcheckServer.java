package com.pi.api;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.languagetool.JLanguageTool;
import org.languagetool.Language;
import org.languagetool.Languages;
import org.languagetool.rules.RuleMatch;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class SpellcheckServer {

    private static final int DEFAULT_PORT = 8090;
    private static final String PATH = "/api/spellcheck";

    private HttpServer server;

    public void start() throws IOException {
        start(DEFAULT_PORT);
    }

    public void start(int port) throws IOException {
        if (server != null) return;

        server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext(PATH, this::handleSpellcheck);
        server.setExecutor(null);
        server.start();
        System.out.println("[SpellcheckServer] Started: http://127.0.0.1:" + port + PATH);
    }

    public void stop() {
        if (server == null) return;
        server.stop(0);
        server = null;
        System.out.println("[SpellcheckServer] Stopped");
    }

    private void handleSpellcheck(HttpExchange exchange) throws IOException {
        addCors(exchange.getResponseHeaders());

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            return;
        }

        String body = readBody(exchange.getRequestBody());
        String text = extractJsonString(body, "text");
        String lang = extractJsonString(body, "language");
        if (lang == null || lang.isBlank()) lang = "fr";
        if (text == null) text = "";

        SpellcheckResult result;
        try {
            result = spellcheckAndAutoCorrect(text, lang);
        } catch (Exception e) {
            sendJson(exchange, 500, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
            return;
        }

        sendJson(exchange, 200, result.toJson());
    }

    private static void addCors(Headers headers) {
        headers.add("Access-Control-Allow-Origin", "*");
        headers.add("Access-Control-Allow-Methods", "POST, OPTIONS");
        headers.add("Access-Control-Allow-Headers", "Content-Type");
        headers.add("Content-Type", "application/json; charset=utf-8");
    }

    private static String readBody(InputStream is) throws IOException {
        byte[] bytes = is.readAllBytes();
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        } finally {
            exchange.close();
        }
    }

    private static SpellcheckResult spellcheckAndAutoCorrect(String original, String languageTag) throws IOException {
        Language language = resolveLanguage(languageTag);
        JLanguageTool tool = new JLanguageTool(language);

        List<RuleMatch> matches = tool.check(original);
        matches.sort(Comparator.comparingInt(RuleMatch::getFromPos).reversed());

        StringBuilder sb = new StringBuilder(original);
        SpellcheckResult res = new SpellcheckResult();

        for (RuleMatch m : matches) {
            var replacements = m.getSuggestedReplacements();
            if (replacements != null && !replacements.isEmpty()) {
                sb.replace(m.getFromPos(), m.getToPos(), replacements.get(0));
            }
            res.addIssue(
                    m.getFromPos(),
                    m.getToPos(),
                    m.getMessage(),
                    replacements
            );
        }

        res.correctedText = sb.toString();
        return res;
    }

    private static Language resolveLanguage(String tag) {
        Locale locale = Locale.forLanguageTag(tag);
        Language lang = Languages.getLanguageForLocale(locale);
        if (lang != null) return lang;

        Language shortCode = Languages.getLanguageForShortCode(tag);
        if (shortCode != null) return shortCode;

        return Languages.getLanguageForShortCode("fr");
    }

    private static String extractJsonString(String json, String key) {
        if (json == null) return null;
        String needle = "\"" + key + "\"";
        int i = json.indexOf(needle);
        if (i < 0) return null;
        int colon = json.indexOf(':', i + needle.length());
        if (colon < 0) return null;

        int firstQuote = json.indexOf('"', colon + 1);
        if (firstQuote < 0) return null;

        int end = findJsonStringEnd(json, firstQuote + 1);
        if (end < 0) return null;

        return unescapeJson(json.substring(firstQuote + 1, end));
    }

    private static int findJsonStringEnd(String s, int from) {
        boolean esc = false;
        for (int i = from; i < s.length(); i++) {
            char c = s.charAt(i);
            if (esc) {
                esc = false;
                continue;
            }
            if (c == '\\') {
                esc = true;
                continue;
            }
            if (c == '"') return i;
        }
        return -1;
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static String unescapeJson(String s) {
        if (s == null) return null;
        return s.replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }

    private static final class SpellcheckResult {
        private String correctedText = "";
        private final StringBuilder issuesJson = new StringBuilder();

        private void addIssue(int from, int to, String message, List<String> replacements) {
            if (issuesJson.length() > 0) issuesJson.append(',');
            issuesJson.append('{')
                    .append("\"fromPos\":").append(from).append(',')
                    .append("\"toPos\":").append(to).append(',')
                    .append("\"message\":\"").append(escapeJson(message)).append("\",")
                    .append("\"replacements\":").append(toJsonArray(replacements))
                    .append('}');
        }

        private String toJson() {
            return "{"
                    + "\"correctedText\":\"" + escapeJson(correctedText) + "\","
                    + "\"issues\":[" + issuesJson + "]"
                    + "}";
        }

        private static String toJsonArray(List<String> list) {
            if (list == null || list.isEmpty()) return "[]";
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                sb.append("\"").append(escapeJson(list.get(i))).append("\"");
            }
            sb.append(']');
            return sb.toString();
        }
    }
}