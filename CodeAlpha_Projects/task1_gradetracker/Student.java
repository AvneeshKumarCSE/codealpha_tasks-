package task1_gradetracker;

import java.util.ArrayList;
import java.util.List;

public class Student {

    private String studentId;
    private String name;
    private List<SubjectGrade> grades;

    public static class SubjectGrade {

        private String subject;
        private double score;

        public SubjectGrade(String subject, double score) {
            this.subject = subject;
            this.score = Math.max(0, Math.min(100, score));
        }

        public String getSubject() {
            return subject;
        }

        public double getScore() {
            return score;
        }

        public void setScore(double score) {
            this.score = Math.max(0, Math.min(100, score));
        }

        public String getLetterGrade() {
            if (score >= 90) {
                return "A+";
            }
            if (score >= 85) {
                return "A";
            }
            if (score >= 80) {
                return "A-";
            }
            if (score >= 75) {
                return "B+";
            }
            if (score >= 70) {
                return "B";
            }
            if (score >= 65) {
                return "B-";
            }
            if (score >= 60) {
                return "C+";
            }
            if (score >= 55) {
                return "C";
            }
            if (score >= 50) {
                return "D";
            }
            return "F";
        }
    }

    public Student(String studentId, String name) {
        this.studentId = studentId;
        this.name = name;
        this.grades = new ArrayList<>();
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<SubjectGrade> getGrades() {
        return grades;
    }

    public void addOrUpdateGrade(String subject, double score) {
        for (SubjectGrade sg : grades) {
            if (sg.getSubject().equalsIgnoreCase(subject)) {
                sg.setScore(score);
                return;
            }
        }
        grades.add(new SubjectGrade(subject, score));
    }

    public void removeSubject(String subject) {
        grades.removeIf(sg -> sg.getSubject().equalsIgnoreCase(subject));
    }

    public double getAverageScore() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        double total = 0;
        for (SubjectGrade sg : grades) {
            total += sg.getScore();
        }
        return total / grades.size();
    }

    public double getHighestScore() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        double max = Double.MIN_VALUE;
        for (SubjectGrade sg : grades) {
            if (sg.getScore() > max) {
                max = sg.getScore();
            }
        }
        return max;
    }

    public String getHighestSubject() {
        if (grades.isEmpty()) {
            return "N/A";
        }
        double max = -1;
        String bestSub = "N/A";
        for (SubjectGrade sg : grades) {
            if (sg.getScore() > max) {
                max = sg.getScore();
                bestSub = sg.getSubject();
            }
        }
        return bestSub + " (" + String.format("%.1f", max) + ")";
    }

    public double getLowestScore() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        double min = Double.MAX_VALUE;
        for (SubjectGrade sg : grades) {
            if (sg.getScore() < min) {
                min = sg.getScore();
            }
        }
        return min;
    }

    public String getLowestSubject() {
        if (grades.isEmpty()) {
            return "N/A";
        }
        double min = Double.MAX_VALUE;
        String worstSub = "N/A";
        for (SubjectGrade sg : grades) {
            if (sg.getScore() < min) {
                min = sg.getScore();
                worstSub = sg.getSubject();
            }
        }
        return worstSub + " (" + String.format("%.1f", min) + ")";
    }

    public String getOverallLetterGrade() {
        double avg = getAverageScore();
        if (grades.isEmpty()) {
            return "N/A";
        }
        if (avg >= 90) {
            return "A+";
        }
        if (avg >= 85) {
            return "A";
        }
        if (avg >= 80) {
            return "A-";
        }
        if (avg >= 75) {
            return "B+";
        }
        if (avg >= 70) {
            return "B";
        }
        if (avg >= 65) {
            return "B-";
        }
        if (avg >= 60) {
            return "C+";
        }
        if (avg >= 55) {
            return "C";
        }
        if (avg >= 50) {
            return "D";
        }
        return "F";
    }

    public double getGPA() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        double totalGPA = 0;
        for (SubjectGrade sg : grades) {
            double score = sg.getScore();
            if (score >= 90) {
                totalGPA += 4.0; 
            }else if (score >= 80) {
                totalGPA += 3.5; 
            }else if (score >= 70) {
                totalGPA += 3.0; 
            }else if (score >= 60) {
                totalGPA += 2.5; 
            }else if (score >= 50) {
                totalGPA += 2.0; 
            }else {
                totalGPA += 0.0;
            }
        }
        return totalGPA / grades.size();
    }
}
