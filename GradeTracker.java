import java.io.*;
import java.util.*;

public class GradeTracker {
    static class Student {
        String name;
        ArrayList<Double> scores = new ArrayList<>();

        Student(String name) { this.name = name.trim(); }

        void addScore(double s) { scores.add(s); }

        double average() {
            if (scores.isEmpty()) return 0.0;
            double sum = 0.0;
            for (double d : scores) sum += d;
            return sum / scores.size();
        }

        double highest() {
            if (scores.isEmpty()) return 0.0;
            double max = scores.get(0);
            for (double d : scores) if (d > max) max = d;
            return max;
        }

        double lowest() {
            if (scores.isEmpty()) return 0.0;
            double min = scores.get(0);
            for (double d : scores) if (d < min) min = d;
            return min;
        }

        String scoresAsString() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < scores.size(); i++) {
                sb.append(scores.get(i));
                if (i < scores.size() - 1) sb.append(";");
            }
            return sb.toString();
        }
    }

    static ArrayList<Student> students = new ArrayList<>();
    static final String STORAGE = "students.csv";
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        loadFromFile();
        while (true) {
            showMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": addStudent(); break;
                case "2": addScoreToStudent(); break;
                case "3": displaySummary(); break;
                case "4": saveToFile(); break;
                case "5": loadFromFile(); break;
                case "6": System.out.println("Exiting. Bye!"); return;
                default: System.out.println("Invalid choice. Try again."); break;
            }
        }
    }

    static void showMenu() {
        System.out.println("\n--- Student Grade Tracker ---");
        System.out.println("1. Add a new student");
        System.out.println("2. Add score to a student");
        System.out.println("3. Display summary report");
        System.out.println("4. Save to file (" + STORAGE + ")");
        System.out.println("5. Load from file (" + STORAGE + ")");
        System.out.println("6. Exit");
        System.out.print("Choose: ");
    }

    static void addStudent() {
        System.out.print("Enter student name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        students.add(new Student(name));
        System.out.println("Student added: " + name);
    }

    static Student findStudentByName(String name) {
        for (Student s : students) if (s.name.equalsIgnoreCase(name.trim())) return s;
        return null;
    }

    static void addScoreToStudent() {
        if (students.isEmpty()) {
            System.out.println("No students yet. Add students first.");
            return;
        }
        System.out.print("Enter student name: ");
        String name = sc.nextLine().trim();
        Student s = findStudentByName(name);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        System.out.print("Enter score (number): ");
        try {
            double score = Double.parseDouble(sc.nextLine().trim());
            s.addScore(score);
            System.out.println("Added score " + score + " to " + s.name);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
        }
    }

    static void displaySummary() {
        if (students.isEmpty()) {
            System.out.println("No students to show.");
            return;
        }
        System.out.println("\n--- Summary Report ---");
        double globalSum = 0.0; int globalCount = 0;
        double globalHigh = Double.NEGATIVE_INFINITY;
        double globalLow = Double.POSITIVE_INFINITY;
        for (Student s : students) {
            System.out.println("Student: " + s.name);
            if (s.scores.isEmpty()) {
                System.out.println("  No scores.");
                continue;
            }
            System.out.printf("  Average: %.2f, Highest: %.2f, Lowest: %.2f, Count: %d\n",
                              s.average(), s.highest(), s.lowest(), s.scores.size());
            for (double val : s.scores) {
                globalSum += val; globalCount++;
                if (val > globalHigh) globalHigh = val;
                if (val < globalLow) globalLow = val;
            }
        }
        if (globalCount > 0) {
            System.out.printf("\nOverall average: %.2f, Overall highest: %.2f, Overall lowest: %.2f\n",
                              globalSum / globalCount, globalHigh, globalLow);
        } else {
            System.out.println("\nNo scores entered overall.");
        }
    }

    static void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(STORAGE))) {
            for (Student s : students) {
                pw.println(escapeCsv(s.name) + "," + s.scoresAsString());
            }
            System.out.println("Saved to " + STORAGE);
        } catch (IOException e) {
            System.out.println("Save error: " + e.getMessage());
        }
    }

    static void loadFromFile() {
        students.clear();
        File f = new File(STORAGE);
        if (!f.exists()) {
            System.out.println("No saved file found (" + STORAGE + "). Starting fresh.");
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                // name,score1;score2
                String[] parts = line.split(",", 2);
                String name = unescapeCsv(parts[0]);
                Student s = new Student(name);
                if (parts.length > 1 && !parts[1].trim().isEmpty()) {
                    String[] scs = parts[1].split(";");
                    for (String t : scs) {
                        try { s.addScore(Double.parseDouble(t.trim())); } catch (Exception ex) {}
                    }
                }
                students.add(s);
            }
            System.out.println("Loaded " + students.size() + " students from " + STORAGE);
        } catch (IOException e) {
            System.out.println("Load error: " + e.getMessage());
        }
    }

    // basic CSV escape (commas)
    static String escapeCsv(String s) {
        if (s.contains(",") || s.contains("\"")) {
            s = s.replace("\"", "\"\"");
            return "\"" + s + "\"";
        }
        return s;
    }
    static String unescapeCsv(String s) {
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length()-1).replace("\"\"", "\"");
        }
        return s;
    }
}
