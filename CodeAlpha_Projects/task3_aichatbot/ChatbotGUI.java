package task3_aichatbot;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.html.HTMLEditorKit;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.PrintWriter;

public class ChatbotGUI extends JFrame {
    private KnowledgeBase knowledgeBase;
    private NLPEngine nlpEngine;

    private JTextPane chatArea;
    private JTextField txtInput;
    private JButton btnSend, btnTrain, btnExport;
    private JLabel lblStatus;
    private StringBuilder chatHtml;

    public ChatbotGUI() {
        knowledgeBase = new KnowledgeBase();
        nlpEngine = new NLPEngine(knowledgeBase);
        chatHtml = new StringBuilder();

        setTitle("Artificial Intelligence Chatbot — CodeAlpha Task 3");
        setSize(920, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initUI();
        appendBotMessage("Hello! I am **CodeAlpha AI Assistant**. How can I help you today? You can choose a quick question below or type your query!");
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(22, 27, 34));
        mainPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(mainPanel);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("🤖 AI Assistant & FAQ Chatbot");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(240, 245, 255));

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerRight.setOpaque(false);

        btnTrain = createButton("+ Train FAQ Bot", new Color(138, 43, 226));
        btnTrain.addActionListener(e -> openTrainBotDialog());

        btnExport = createButton("Save Transcript", new Color(46, 125, 50));
        btnExport.addActionListener(e -> exportTranscript());

        headerRight.add(btnTrain);
        headerRight.add(btnExport);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(headerRight, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Quick FAQ Suggestion Bar
        JPanel suggestionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        suggestionBar.setOpaque(false);
        suggestionBar.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(50, 60, 80)), "Quick FAQ Prompts",
                0, 0, new Font("Segoe UI", Font.PLAIN, 11), new Color(160, 175, 200)));

        String[] quickPrompts = {
                "What is CodeAlpha Internship?",
                "List available project tasks",
                "What are Java programming perks?",
                "How to contact support?",
                "Explain NLP features"
        };

        for (String q : quickPrompts) {
            JButton chip = new JButton(q);
            chip.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            chip.setBackground(new Color(36, 44, 58));
            chip.setForeground(new Color(200, 215, 245));
            chip.setFocusPainted(false);
            chip.setCursor(new Cursor(Cursor.HAND_CURSOR));
            chip.addActionListener(e -> {
                txtInput.setText(q);
                handleSend();
            });
            suggestionBar.add(chip);
        }

        // Chat View Area (HTML rendered bubbles)
        chatArea = new JTextPane();
        chatArea.setEditable(false);
        chatArea.setEditorKit(new HTMLEditorKit());
        chatArea.setBackground(new Color(29, 35, 45));

        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(50, 60, 80)));
        scrollPane.getViewport().setBackground(new Color(29, 35, 45));

        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setOpaque(false);
        centerPanel.add(suggestionBar, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Bottom Input Controls
        JPanel inputPanel = new JPanel(new BorderLayout(10, 0));
        inputPanel.setOpaque(false);

        txtInput = new JTextField();
        txtInput.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtInput.setBackground(new Color(36, 44, 58));
        txtInput.setForeground(Color.WHITE);
        txtInput.setCaretColor(Color.WHITE);
        txtInput.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 75, 100)),
                new EmptyBorder(10, 12, 10, 12)));

        txtInput.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleSend();
                }
            }
        });

        btnSend = createButton("Send ➢", new Color(41, 98, 255));
        btnSend.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSend.setPreferredSize(new Dimension(100, 42));
        btnSend.addActionListener(e -> handleSend());

        inputPanel.add(txtInput, BorderLayout.CENTER);
        inputPanel.add(btnSend, BorderLayout.EAST);

        // Status Footer
        lblStatus = new JLabel("Status: Ready | NLP Engine: Online");
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblStatus.setForeground(new Color(150, 165, 185));

        JPanel bottomBox = new JPanel(new BorderLayout(5, 5));
        bottomBox.setOpaque(false);
        bottomBox.add(inputPanel, BorderLayout.CENTER);
        bottomBox.add(lblStatus, BorderLayout.SOUTH);

        mainPanel.add(bottomBox, BorderLayout.SOUTH);

        updateChatHTML();
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void handleSend() {
        String query = txtInput.getText().trim();
        if (query.isEmpty()) return;

        appendUserMessage(query);
        txtInput.setText("");

        // Process with NLP engine
        NLPEngine.ResponseResult result = nlpEngine.processInput(query);

        // Update Status
        lblStatus.setText(String.format("Intent: %s | Sentiment: %s | Confidence: %.0f%%",
                result.getDetectedIntent(), result.getSentiment(), result.getConfidence() * 100));

        // Simulated bot response delay
        Timer timer = new Timer(300, e -> {
            appendBotMessage(result.getReplyText());
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void appendUserMessage(String message) {
        String msgEscaped = message.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        chatHtml.append("<div style='text-align: right; margin: 8px 10px;'>")
                .append("<span style='background-color: #2962FF; color: white; padding: 8px 14px; border-radius: 12px; font-family: Segoe UI, sans-serif; font-size: 13px; display: inline-block;'>")
                .append(msgEscaped)
                .append("</span></div>");
        updateChatHTML();
    }

    private void appendBotMessage(String message) {
        String formatted = message.replace("\n", "<br>")
                .replaceAll("\\*\\*(.*?)\\*\\*", "<b>$1</b>");

        chatHtml.append("<div style='text-align: left; margin: 8px 10px;'>")
                .append("<span style='background-color: #2A3342; color: #E2E8F0; padding: 8px 14px; border-radius: 12px; font-family: Segoe UI, sans-serif; font-size: 13px; border: 1px solid #3B475A; display: inline-block;'>")
                .append("<b>🤖 Bot:</b> ").append(formatted)
                .append("</span></div>");
        updateChatHTML();
    }

    private void updateChatHTML() {
        String fullDoc = "<html><body style='background-color: #1D232D; font-family: Segoe UI, sans-serif; padding: 10px;'>"
                + chatHtml.toString() + "</body></html>";
        chatArea.setText(fullDoc);
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }

    private void openTrainBotDialog() {
        JTextField categoryField = new JTextField();
        JTextField keywordsField = new JTextField();
        JTextArea responseArea = new JTextArea(4, 20);

        Object[] message = {
                "Category:", categoryField,
                "Keywords (comma-separated):", keywordsField,
                "Bot Response:", new JScrollPane(responseArea)
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Train FAQ Knowledge Base", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String cat = categoryField.getText().trim();
            String kwStr = keywordsField.getText().trim();
            String resp = responseArea.getText().trim();

            if (cat.isEmpty() || kwStr.isEmpty() || resp.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required for FAQ training!", "Training Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            java.util.List<String> keywords = java.util.Arrays.asList(kwStr.split(","));
            knowledgeBase.addFAQ(cat, keywords, resp);
            JOptionPane.showMessageDialog(this, "Successfully trained bot with new FAQ: " + cat, "Training Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void exportTranscript() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Chat Transcript");
        fileChooser.setSelectedFile(new File("chat_transcript.txt"));
        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            try (PrintWriter writer = new PrintWriter(fileToSave)) {
                String plainText;
                try {
                    plainText = chatArea.getDocument().getText(0, chatArea.getDocument().getLength());
                } catch (javax.swing.text.BadLocationException ble) {
                    plainText = chatArea.getText().replaceAll("<[^>]*>", "");
                }
                writer.println("CODEALPHA AI CHATBOT TRANSCRIPT");
                writer.println("==================================");
                writer.println(plainText);
                JOptionPane.showMessageDialog(this, "Transcript saved to " + fileToSave.getAbsolutePath(), "Saved", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error saving transcript: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ChatbotGUI().setVisible(true);
        });
    }
}
