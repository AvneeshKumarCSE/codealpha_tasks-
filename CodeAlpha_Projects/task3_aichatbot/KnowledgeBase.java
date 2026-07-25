package task3_aichatbot;

import java.util.*;

public class KnowledgeBase {
    public static class FAQEntry {
        private String category;
        private List<String> keywords;
        private String response;

        public FAQEntry(String category, List<String> keywords, String response) {
            this.category = category;
            this.keywords = keywords;
            this.response = response;
        }

        public String getCategory() { return category; }
        public List<String> getKeywords() { return keywords; }
        public String getResponse() { return response; }
    }

    private List<FAQEntry> faqEntries;
    private Map<String, String> directIntentResponses;

    public KnowledgeBase() {
        this.faqEntries = new ArrayList<>();
        this.directIntentResponses = new HashMap<>();
        loadDefaultKnowledge();
    }

    private void loadDefaultKnowledge() {
        // Greetings
        addIntent("GREETING", "Hello there! I am CodeAlpha AI Assistant. How can I help you today?");
        addIntent("GOODBYE", "Goodbye! Have a great day ahead!");
        addIntent("THANKS", "You're very welcome! Let me know if you need anything else.");
        addIntent("IDENTITY", "I am a Java-based Artificial Intelligence Assistant built for CodeAlpha's Internship Project.");

        // FAQs
        addFAQ("Internship", Arrays.asList("internship", "codealpha", "certificate", "perks", "stipend"),
                "CodeAlpha Internship offers real-world Java development experience, QR-verified completion certificates, letters of recommendation, and placement support!");

        addFAQ("Java", Arrays.asList("java", "jdk", "swing", "oop", "multithreading"),
                "Java is a high-level, class-based, object-oriented programming language designed to have as few implementation dependencies as possible.");

        addFAQ("Project Tasks", Arrays.asList("tasks", "projects", "grade tracker", "stock trading", "chatbot", "hotel reservation"),
                "The CodeAlpha Java domain includes 4 projects: Student Grade Tracker, Stock Trading Platform, AI Chatbot, and Hotel Reservation System!");

        addFAQ("Data Science & AI", Arrays.asList("ai", "nlp", "machine learning", "neural", "python", "model"),
                "Artificial Intelligence and NLP allow systems to process natural language input, classify intents, and generate meaningful responses autonomously.");

        addFAQ("Contact Support", Arrays.asList("contact", "email", "whatsapp", "support", "helpdesk"),
                "You can reach CodeAlpha support via email at services@codealpha.tech or WhatsApp at +91 9336576683.");
    }

    public void addIntent(String intentKey, String response) {
        directIntentResponses.put(intentKey.toUpperCase(), response);
    }

    public void addFAQ(String category, List<String> keywords, String response) {
        faqEntries.add(new FAQEntry(category, keywords, response));
    }

    public String getIntentResponse(String intentKey) {
        return directIntentResponses.get(intentKey.toUpperCase());
    }

    public List<FAQEntry> getFaqEntries() {
        return faqEntries;
    }
}
