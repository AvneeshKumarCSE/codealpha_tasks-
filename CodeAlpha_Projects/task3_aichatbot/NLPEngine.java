package task3_aichatbot;

import java.util.*;

public class NLPEngine {
    private KnowledgeBase knowledgeBase;

    public NLPEngine(KnowledgeBase knowledgeBase) {
        this.knowledgeBase = knowledgeBase;
    }

    public static class ResponseResult {
        private String replyText;
        private String detectedIntent;
        private String sentiment;
        private double confidence;

        public ResponseResult(String replyText, String detectedIntent, String sentiment, double confidence) {
            this.replyText = replyText;
            this.detectedIntent = detectedIntent;
            this.sentiment = sentiment;
            this.confidence = confidence;
        }

        public String getReplyText() { return replyText; }
        public String getDetectedIntent() { return detectedIntent; }
        public String getSentiment() { return sentiment; }
        public double getConfidence() { return confidence; }
    }

    public ResponseResult processInput(String userInput) {
        if (userInput == null || userInput.trim().isEmpty()) {
            return new ResponseResult("Please type something so I can assist you!", "UNKNOWN", "NEUTRAL", 0.0);
        }

        String normalized = userInput.toLowerCase().replaceAll("[^a-zA-Z0-9\\s]", " ").trim();
        List<String> tokens = Arrays.asList(normalized.split("\\s+"));

        String sentiment = detectSentiment(tokens);

        // 1. Direct Greetings / Small talk check
        if (matchesAny(tokens, "hi", "hello", "hey", "greetings", "good morning", "good evening")) {
            return new ResponseResult(knowledgeBase.getIntentResponse("GREETING"), "GREETING", sentiment, 0.98);
        }
        if (matchesAny(tokens, "bye", "goodbye", "see ya", "exit", "quit", "farewell")) {
            return new ResponseResult(knowledgeBase.getIntentResponse("GOODBYE"), "GOODBYE", sentiment, 0.98);
        }
        if (matchesAny(tokens, "thanks", "thank you", "thx", "awesome", "great")) {
            return new ResponseResult(knowledgeBase.getIntentResponse("THANKS"), "THANKS", sentiment, 0.95);
        }
        if (matchesAny(tokens, "who are you", "what is your name", "your name", "who created you", "who made you")) {
            return new ResponseResult(knowledgeBase.getIntentResponse("IDENTITY"), "IDENTITY", sentiment, 0.95);
        }

        // 2. Keyword & FAQ Matching Score algorithm
        KnowledgeBase.FAQEntry bestMatch = null;
        int maxScore = 0;

        for (KnowledgeBase.FAQEntry entry : knowledgeBase.getFaqEntries()) {
            int score = 0;
            for (String kw : entry.getKeywords()) {
                if (normalized.contains(kw.toLowerCase())) {
                    score += 2;
                }
                for (String t : tokens) {
                    if (t.equalsIgnoreCase(kw)) {
                        score += 1;
                    }
                }
            }
            if (score > maxScore) {
                maxScore = score;
                bestMatch = entry;
            }
        }

        if (bestMatch != null && maxScore >= 2) {
            double confidence = Math.min(0.95, 0.50 + (maxScore * 0.10));
            return new ResponseResult(bestMatch.getResponse(), "FAQ_" + bestMatch.getCategory().toUpperCase(), sentiment, confidence);
        }

        // 3. Fallback AI response generator
        String fallback = generateSmartFallback(normalized, sentiment);
        return new ResponseResult(fallback, "FALLBACK_RULE", sentiment, 0.35);
    }

    private boolean matchesAny(List<String> tokens, String... targets) {
        String fullString = String.join(" ", tokens);
        for (String target : targets) {
            if (fullString.contains(target) || tokens.contains(target)) {
                return true;
            }
        }
        return false;
    }

    private String detectSentiment(List<String> tokens) {
        int posCount = 0;
        int negCount = 0;
        List<String> positiveWords = Arrays.asList("good", "great", "excellent", "awesome", "happy", "love", "like", "wonderful", "nice");
        List<String> negativeWords = Arrays.asList("bad", "terrible", "poor", "hate", "worst", "error", "broken", "angry", "difficult");

        for (String t : tokens) {
            if (positiveWords.contains(t)) posCount++;
            if (negativeWords.contains(t)) negCount++;
        }

        if (posCount > negCount) return "POSITIVE";
        if (negCount > posCount) return "NEGATIVE";
        return "NEUTRAL";
    }

    private String generateSmartFallback(String text, String sentiment) {
        if (sentiment.equals("POSITIVE")) {
            return "Glad to hear that! Could you rephrase or ask more specifically about Java, CodeAlpha tasks, or support?";
        }
        if (sentiment.equals("NEGATIVE")) {
            return "I apologize for any difficulty. I am continuously learning! Try asking about 'CodeAlpha internship', 'Java tasks', or 'Contact info'.";
        }
        return "I'm not completely sure about that query yet. Try asking me about 'Student Grade Tracker', 'Stock Trading', 'Hotel System', or 'CodeAlpha Perks'.";
    }
}
