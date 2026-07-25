import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

import task1_gradetracker.GradeTrackerGUI;
import task2_stocktrading.StockTradingGUI;
import task3_aichatbot.ChatbotGUI;
import task4_hotelreservation.HotelReservationGUI;

public class CodeAlphaLauncher extends JFrame {

    public CodeAlphaLauncher() {
        setTitle("CodeAlpha Java Programming Internship — Task Suite Launcher");
        setSize(850, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initUI();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(15, 18, 26));
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
        setContentPane(mainPanel);

        // Header Banner
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("🚀 CodeAlpha Java Projects Hub", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(240, 245, 255));

        JLabel subTitleLabel = new JLabel("Select any completed task below to launch its interactive Java GUI application", SwingConstants.CENTER);
        subTitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subTitleLabel.setForeground(new Color(160, 175, 205));

        headerPanel.add(titleLabel);
        headerPanel.add(subTitleLabel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Center Grid with 4 Cards
        JPanel gridPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        gridPanel.setOpaque(false);

        gridPanel.add(createTaskCard(
                "Task 1: Student Grade Tracker",
                "📊 Input & manage student scores, calculate averages/highest/lowest stats, view GPA, and export reports.",
                new Color(41, 98, 255),
                e -> new GradeTrackerGUI().setVisible(true)
        ));

        gridPanel.add(createTaskCard(
                "Task 2: Stock Trading Platform",
                "📈 Live simulated stock market ticker, portfolio valuation tracking, buy/sell execution, & order ledger.",
                new Color(46, 125, 50),
                e -> new StockTradingGUI().setVisible(true)
        ));

        gridPanel.add(createTaskCard(
                "Task 3: AI Chatbot Assistant",
                "🤖 Intelligent Java NLP chatbot with intent recognition, FAQ response knowledge base, & dynamic training.",
                new Color(138, 43, 226),
                e -> new ChatbotGUI().setVisible(true)
        ));

        gridPanel.add(createTaskCard(
                "Task 4: Hotel Reservation System",
                "🏨 Room search & categorization (Standard, Deluxe, Suite), booking & cancellation, & payment simulation.",
                new Color(230, 81, 0),
                e -> new HotelReservationGUI().setVisible(true)
        ));

        mainPanel.add(gridPanel, BorderLayout.CENTER);

        // Footer
        JLabel footerLabel = new JLabel("Developed for CodeAlpha Java Programming Internship — All 4 Tasks Fully Implemented", SwingConstants.CENTER);
        footerLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        footerLabel.setForeground(new Color(120, 135, 160));
        mainPanel.add(footerLabel, BorderLayout.SOUTH);
    }

    private JPanel createTaskCard(String title, String description, Color accentColor, java.awt.event.ActionListener launchAction) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(new Color(26, 32, 45));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 60, 80), 1),
                new EmptyBorder(15, 15, 15, 15)));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(Color.WHITE);

        JTextArea txtDesc = new JTextArea(description);
        txtDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtDesc.setForeground(new Color(180, 195, 220));
        txtDesc.setWrapStyleWord(true);
        txtDesc.setLineWrap(true);
        txtDesc.setEditable(false);
        txtDesc.setOpaque(false);

        JButton btnLaunch = new JButton("Launch Application ➢");
        btnLaunch.setBackground(accentColor);
        btnLaunch.setForeground(Color.WHITE);
        btnLaunch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLaunch.setFocusPainted(false);
        btnLaunch.setBorder(new EmptyBorder(10, 15, 10, 15));
        btnLaunch.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLaunch.addActionListener(launchAction);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(txtDesc, BorderLayout.CENTER);
        card.add(btnLaunch, BorderLayout.SOUTH);

        return card;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new CodeAlphaLauncher().setVisible(true);
        });
    }
}
