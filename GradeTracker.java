import java.io.*;
import java.util.*;

public class GradeTracker {

    static class Subject {

        String name;
        double marks;

        Subject(String name, double marks) {
            this.name = name;
            this.marks = marks;
        }
    }

    static class Student {

        String name;
        ArrayList<Subject> subjects = new ArrayList<>();

        Student(String name) {
            this.name = name;
        }

        void addSubject(String subjectName, double marks) {
            subjects.add(new Subject(subjectName, marks));
        }

        double average() {
            if (subjects.isEmpty()) return 0.0;
            double sum = 0;
            for (Subject s : subjects) sum += s.marks;
            return sum / subjects.size();
        }

        double highest() {
            if (subjects.isEmpty()) return 0.0;
            double max = subjects.get(0).marks;
            for (Subject s : subjects) if (s.marks > max) max = s.marks;
            return max;
        }

        double lowest() {
            if (subjects.isEmpty()) return 0.0;
            double min = subjects.get(0).marks;
            for (Subject s : subjects) if (s.marks < min) min = s.marks;
            return min;
        }

        String toCSV() {
            StringBuilder sb = new StringBuilder();
            sb.append(name).append(",");
            for (int i = 0; i < subjects.size(); i++) {
                sb
                    .append(subjects.get(i).name)
                    .append(":")
                    .append(subjects.get(i).marks);
                if (i < subjects.size() - 1) sb.append(";");
            }
            return sb.toString();
        }

        static Student fromCSV(String line) {
            String[] parts = line.split(",", 2);
            if (parts.length < 1) return null;
            Student s = new Student(parts[0]);
            if (parts.length == 2 && !parts[1].trim().isEmpty()) {
                String[] subjParts = parts[1].split(";");
                for (String sub : subjParts) {
                    String[] sm = sub.split(":");
                    if (sm.length == 2) {
                        try {
                            s.addSubject(sm[0], Double.parseDouble(sm[1]));
                        } catch (Exception e) {}
                    }
                }
            }
            return s;
        }
    }

    static ArrayList<Student> students = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);
    static final String FILE = "students.csv";

    public static void main(String[] args) {
        loadFromFile();
        while (true) {
            showMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    addStudent();
                    break;
                case "2":
                    addSubjectMarks();
                    break;
                case "3":
                    showStudentReport();
                    break;
                case "4":
                    showAllStudents();
                    break;
                case "5":
                    saveToFile();
                    break;
                case "6":
                    loadFromFile();
                    break;
                case "7":
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid choice.");
                    break;
            }
        }
    }

    static void showMenu() {
        System.out.println("\n--- Student Grade Tracker ---");
        System.out.println("1. Add new student");
        System.out.println("2. Add subject & marks to a student");
        System.out.println("3. Show report of a student");
        System.out.println("4. Show all students");
        System.out.println("5. Save to file");
        System.out.println("6. Load from file");
        System.out.println("7. Exit");
        System.out.print("Choose: ");
    }

    static void addStudent() {
        System.out.print("Enter student name: ");
        String name = sc.nextLine().trim();
        if (findStudent(name) != null) {
            System.out.println("Student already exists.");
            return;
        }
        students.add(new Student(name));
        System.out.println("Student added: " + name);
    }

    static void addSubjectMarks() {
        if (students.isEmpty()) {
            System.out.println("No students yet.");
            return;
        }
        System.out.print("Enter student name: ");
        String name = sc.nextLine().trim();
        Student s = findStudent(name);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        System.out.print("Enter subject name: ");
        String sub = sc.nextLine().trim();
        System.out.print("Enter marks: ");
        try {
            double m = Double.parseDouble(sc.nextLine().trim());
            s.addSubject(sub, m);
            System.out.println(
                "Added " + sub + " with marks " + m + " for " + s.name
            );
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
        }
    }

    static void showStudentReport() {
        System.out.print("Enter student name: ");
        String name = sc.nextLine().trim();
        Student s = findStudent(name);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("\n--- Report for " + s.name + " ---");
        if (s.subjects.isEmpty()) {
            System.out.println("No subjects added yet.");
            return;
        }
        for (Subject sub : s.subjects) {
            System.out.println(sub.name + " : " + sub.marks);
        }
        System.out.printf(
            "Average: %.2f | Highest: %.2f | Lowest: %.2f\n",
            s.average(),
            s.highest(),
            s.lowest()
        );
    }

    static void showAllStudents() {
        if (students.isEmpty()) {
            System.out.println("No students yet.");
            return;
        }
        System.out.println("\n--- All Students ---");
        for (Student s : students) {
            System.out.println(
                s.name + " (" + s.subjects.size() + " subjects)"
            );
        }
    }

    static Student findStudent(String name) {
        for (Student s : students) {
            if (s.name.equalsIgnoreCase(name)) return s;
        }
        return null;
    }

    static void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE))) {
            for (Student s : students) {
                pw.println(s.toCSV());
            }
            System.out.println("Saved to " + FILE);
        } catch (IOException e) {
            System.out.println("Save error: " + e.getMessage());
        }
    }

    static void loadFromFile() {
        students.clear();
        File f = new File(FILE);
        if (!f.exists()) {
            System.out.println("No saved file found. Starting fresh.");
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                Student s = Student.fromCSV(line);
                if (s != null) students.add(s);
            }
            System.out.println(
                "Loaded " + students.size() + " students from " + FILE
            );
        } catch (IOException e) {
            System.out.println("Load error: " + e.getMessage());
        }
    }
}
