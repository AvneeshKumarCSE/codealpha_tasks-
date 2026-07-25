package task1_gradetracker;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;

public class GradeTrackerGUI extends JFrame {
    private GradeTracker tracker;
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JLabel lblClassAvg, lblTopStudent, lblHighestScore, lblLowestScore;
    private JTextArea txtSubjectDetails;

    public GradeTrackerGUI() {
        tracker = new GradeTracker();
        setTitle("Student Grade Tracker — CodeAlpha Task 1");
        setSize(1000, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initUI();
        refreshData();
    }

    private void initUI() {
        // Main Container
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(24, 26, 32));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        setContentPane(mainPanel);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("📊 Student Grade Tracker");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(240, 240, 245));

        JLabel subtitle = new JLabel("Manage student grades, calculate statistical metrics & generate reports");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(160, 165, 180));

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        titleBox.add(titleLabel);
        titleBox.add(subtitle);
        headerPanel.add(titleBox, BorderLayout.WEST);

        JButton btnExport = createStyledButton("Export CSV", new Color(46, 117, 89));
        btnExport.addActionListener(e -> exportCSV());
        headerPanel.add(btnExport, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Center Content Split
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(620);
        splitPane.setOpaque(false);
        splitPane.setBackground(new Color(24, 26, 32));

        // Left Table View
        JPanel tablePanel = new JPanel(new BorderLayout(10, 10));
        tablePanel.setOpaque(false);

        String[] columns = {"Student ID", "Name", "Subjects", "Average", "Highest", "Lowest", "Grade", "GPA"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        studentTable = new JTable(tableModel);
        studentTable.setBackground(new Color(33, 37, 45));
        studentTable.setForeground(Color.WHITE);
        studentTable.setGridColor(new Color(50, 55, 65));
        studentTable.setRowHeight(28);
        studentTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        studentTable.getTableHeader().setBackground(new Color(45, 50, 62));
        studentTable.getTableHeader().setForeground(new Color(220, 225, 240));
        studentTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Center render for numbers
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < studentTable.getColumnCount(); i++) {
            studentTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showStudentDetails();
            }
        });

        JScrollPane tableScroll = new JScrollPane(studentTable);
        tableScroll.getViewport().setBackground(new Color(33, 37, 45));
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(50, 55, 65)));
        tablePanel.add(tableScroll, BorderLayout.CENTER);

        // Buttons Bar below table
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        btnBar.setOpaque(false);

        JButton btnAddStudent = createStyledButton("+ Add Student", new Color(64, 123, 255));
        btnAddStudent.addActionListener(e -> openAddStudentDialog());

        JButton btnAddGrade = createStyledButton("+ Add Grade", new Color(138, 43, 226));
        btnAddGrade.addActionListener(e -> openAddGradeDialog());

        JButton btnDeleteStudent = createStyledButton("Delete Student", new Color(210, 60, 60));
        btnDeleteStudent.addActionListener(e -> deleteSelectedStudent());

        btnBar.add(btnAddStudent);
        btnBar.add(btnAddGrade);
        btnBar.add(btnDeleteStudent);
        tablePanel.add(btnBar, BorderLayout.SOUTH);

        splitPane.setLeftComponent(tablePanel);

        // Right Detail & Stats Panel
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setOpaque(false);

        // Subject breakdown area
        JPanel detailBox = new JPanel(new BorderLayout());
        detailBox.setOpaque(false);
        detailBox.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 75, 90)), "Subject Breakdown",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), new Color(200, 205, 220)));

        txtSubjectDetails = new JTextArea();
        txtSubjectDetails.setEditable(false);
        txtSubjectDetails.setBackground(new Color(33, 37, 45));
        txtSubjectDetails.setForeground(new Color(230, 235, 245));
        txtSubjectDetails.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtSubjectDetails.setBorder(new EmptyBorder(10, 10, 10, 10));
        txtSubjectDetails.setText("Select a student from table to view course breakdown.");

        JScrollPane detailScroll = new JScrollPane(txtSubjectDetails);
        detailScroll.setBorder(null);
        detailBox.add(detailScroll, BorderLayout.CENTER);

        rightPanel.add(detailBox, BorderLayout.CENTER);

        // Class Stats summary cards
        JPanel statsPanel = new JPanel(new GridLayout(4, 1, 8, 8));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 75, 90)), "Class Performance Summary",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), new Color(200, 205, 220)));

        lblClassAvg = createStatCard("Class Average", "0.0");
        lblTopStudent = createStatCard("Top Performer", "None");
        lblHighestScore = createStatCard("Highest Score", "0.0");
        lblLowestScore = createStatCard("Lowest Score", "0.0");

        statsPanel.add(lblClassAvg);
        statsPanel.add(lblTopStudent);
        statsPanel.add(lblHighestScore);
        statsPanel.add(lblLowestScore);

        rightPanel.add(statsPanel, BorderLayout.SOUTH);
        splitPane.setRightComponent(rightPanel);

        mainPanel.add(splitPane, BorderLayout.CENTER);
    }

    private JLabel createStatCard(String title, String val) {
        JLabel lbl = new JLabel("  " + title + ": " + val);
        lbl.setOpaque(true);
        lbl.setBackground(new Color(38, 42, 53));
        lbl.setForeground(new Color(220, 225, 240));
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(55, 60, 75)),
                new EmptyBorder(6, 8, 6, 8)));
        return lbl;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void refreshData() {
        tableModel.setRowCount(0);
        for (Student s : tracker.getAllStudents()) {
            tableModel.addRow(new Object[]{
                    s.getStudentId(),
                    s.getName(),
                    s.getGrades().size(),
                    String.format("%.2f", s.getAverageScore()),
                    String.format("%.1f", s.getHighestScore()),
                    String.format("%.1f", s.getLowestScore()),
                    s.getOverallLetterGrade(),
                    String.format("%.1f", s.getGPA())
            });
        }

        // Update class stats
        lblClassAvg.setText("  Class Average: " + String.format("%.2f", tracker.getClassAverage()));
        Student top = tracker.getTopStudent();
        lblTopStudent.setText("  Top Performer: " + (top != null ? top.getName() + " (" + String.format("%.1f", top.getAverageScore()) + ")" : "N/A"));
        lblHighestScore.setText("  Highest Score: " + String.format("%.1f", tracker.getHighestIndividualScore()));
        lblLowestScore.setText("  Lowest Score: " + String.format("%.1f", tracker.getLowestIndividualScore()));
    }

    private void showStudentDetails() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            txtSubjectDetails.setText("Select a student from table to view course breakdown.");
            return;
        }

        String studentId = (String) tableModel.getValueAt(selectedRow, 0);
        Student s = tracker.findStudentById(studentId);
        if (s == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append("STUDENT GRADE REPORT\n");
        sb.append("===============================\n");
        sb.append("ID      : ").append(s.getStudentId()).append("\n");
        sb.append("Name    : ").append(s.getName()).append("\n");
        sb.append("Average : ").append(String.format("%.2f", s.getAverageScore())).append("\n");
        sb.append("GPA     : ").append(s.getGPA()).append(" / 4.0\n");
        sb.append("Grade   : ").append(s.getOverallLetterGrade()).append("\n\n");
        sb.append("COURSES & SCORES:\n");
        sb.append("-------------------------------\n");
        if (s.getGrades().isEmpty()) {
            sb.append("No course grades added yet.\n");
        } else {
            for (Student.SubjectGrade sg : s.getGrades()) {
                sb.append(String.format("%-20s : %6.2f  [%s]\n", sg.getSubject(), sg.getScore(), sg.getLetterGrade()));
            }
        }
        sb.append("-------------------------------\n");
        sb.append("Highest : ").append(s.getHighestSubject()).append("\n");
        sb.append("Lowest  : ").append(s.getLowestSubject()).append("\n");

        txtSubjectDetails.setText(sb.toString());
    }

    private void openAddStudentDialog() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        Object[] message = {
                "Student ID:", idField,
                "Student Name:", nameField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add New Student", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            if (id.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "ID and Name cannot be empty!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (tracker.findStudentById(id) != null) {
                JOptionPane.showMessageDialog(this, "Student ID already exists!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            tracker.addStudent(new Student(id, name));
            refreshData();
        }
    }

    private void openAddGradeDialog() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student from the table first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String studentId = (String) tableModel.getValueAt(selectedRow, 0);
        Student student = tracker.findStudentById(studentId);

        JTextField subjectField = new JTextField();
        JTextField scoreField = new JTextField();
        Object[] message = {
                "Student: " + student.getName() + " (" + student.getStudentId() + ")",
                "Subject Name:", subjectField,
                "Score (0 - 100):", scoreField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add / Update Subject Score", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String subject = subjectField.getText().trim();
            String scoreStr = scoreField.getText().trim();
            if (subject.isEmpty() || scoreStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Subject and score are required!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                double score = Double.parseDouble(scoreStr);
                if (score < 0 || score > 100) {
                    JOptionPane.showMessageDialog(this, "Score must be between 0 and 100.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                student.addOrUpdateGrade(subject, score);
                refreshData();
                showStudentDetails();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid numeric score.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String studentId = (String) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete student " + studentId + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            tracker.removeStudent(studentId);
            refreshData();
            txtSubjectDetails.setText("Select a student from table to view course breakdown.");
        }
    }

    private void exportCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Grades to CSV");
        fileChooser.setSelectedFile(new File("student_grades_report.csv"));
        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            try {
                tracker.exportToCSV(fileToSave);
                JOptionPane.showMessageDialog(this, "Report successfully exported to " + fileToSave.getAbsolutePath(), "Export Successful", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error exporting CSV: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new GradeTrackerGUI().setVisible(true);
        });
    }
}
