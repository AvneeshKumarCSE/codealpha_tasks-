package task1_gradetracker;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class GradeTracker {

    private List<Student> students;

    public GradeTracker() {
        this.students = new ArrayList<>();
        loadSampleData();
    }

    public void addStudent(Student student) {
        students.add(student);
    }

    public boolean removeStudent(String studentId) {
        return students.removeIf(s -> s.getStudentId().equalsIgnoreCase(studentId));
    }

    public Student findStudentById(String studentId) {
        for (Student s : students) {
            if (s.getStudentId().equalsIgnoreCase(studentId)) {
                return s;
            }
        }
        return null;
    }

    public List<Student> getAllStudents() {
        return students;
    }

    public double getClassAverage() {
        if (students.isEmpty()) {
            return 0.0;
        }
        double total = 0;
        int count = 0;
        for (Student s : students) {
            if (!s.getGrades().isEmpty()) {
                total += s.getAverageScore();
                count++;
            }
        }
        return count == 0 ? 0.0 : total / count;
    }

    public Student getTopStudent() {
        if (students.isEmpty()) {
            return null;
        }
        Student top = null;
        double maxAvg = -1;
        for (Student s : students) {
            if (!s.getGrades().isEmpty() && s.getAverageScore() > maxAvg) {
                maxAvg = s.getAverageScore();
                top = s;
            }
        }
        return top;
    }

    public Student getLowestStudent() {
        if (students.isEmpty()) {
            return null;
        }
        Student lowest = null;
        double minAvg = Double.MAX_VALUE;
        for (Student s : students) {
            if (!s.getGrades().isEmpty() && s.getAverageScore() < minAvg) {
                minAvg = s.getAverageScore();
                lowest = s;
            }
        }
        return lowest;
    }

    public double getHighestIndividualScore() {
        double max = 0;
        for (Student s : students) {
            if (s.getHighestScore() > max) {
                max = s.getHighestScore();
            }
        }
        return max;
    }

    public double getLowestIndividualScore() {
        double min = 100;
        boolean found = false;
        for (Student s : students) {
            if (!s.getGrades().isEmpty()) {
                found = true;
                if (s.getLowestScore() < min) {
                    min = s.getLowestScore();
                }
            }
        }
        return found ? min : 0;
    }

    private void loadSampleData() {
        Student s1 = new Student("STU101", "Alice Johnson");
        s1.addOrUpdateGrade("Mathematics", 94.5);
        s1.addOrUpdateGrade("Physics", 88.0);
        s1.addOrUpdateGrade("Computer Science", 96.0);
        s1.addOrUpdateGrade("English", 91.0);

        Student s2 = new Student("STU102", "Bob Smith");
        s2.addOrUpdateGrade("Mathematics", 72.0);
        s2.addOrUpdateGrade("Physics", 65.5);
        s2.addOrUpdateGrade("Computer Science", 81.0);
        s2.addOrUpdateGrade("English", 78.0);

        Student s3 = new Student("STU103", "Charlie Davis");
        s3.addOrUpdateGrade("Mathematics", 85.0);
        s3.addOrUpdateGrade("Physics", 92.5);
        s3.addOrUpdateGrade("Computer Science", 89.0);
        s3.addOrUpdateGrade("English", 84.0);

        Student s4 = new Student("STU104", "Diana Prince");
        s4.addOrUpdateGrade("Mathematics", 98.0);
        s4.addOrUpdateGrade("Physics", 95.0);
        s4.addOrUpdateGrade("Computer Science", 99.0);
        s4.addOrUpdateGrade("English", 93.5);

        students.add(s1);
        students.add(s2);
        students.add(s3);
        students.add(s4);
    }

    public void exportToCSV(File file) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("StudentID,Name,Subject,Score,Grade");
            for (Student s : students) {
                for (Student.SubjectGrade sg : s.getGrades()) {
                    writer.printf("%s,\"%s\",\"%s\",%.2f,%s%n",
                            s.getStudentId(), s.getName(), sg.getSubject(), sg.getScore(), sg.getLetterGrade());
                }
            }
        }
    }
}
