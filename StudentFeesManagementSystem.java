import java.io.*;
import java.util.*;

/**
 * Student Fees Management System
 * ------------------------------------------------
 * A console-based Java application to manage student records and their
 * fee payments. Data is persisted to a local text file ("students.txt")
 * so records survive between program runs.
 *
 * Features:
 *  1. Add a new student
 *  2. View all students
 *  3. Search student by ID
 *  4. Pay fees (partial or full payment)
 *  5. View fee status (paid / due) of a student
 *  6. Update student details
 *  7. Delete a student record
 *  8. Exit (auto-saves data)
 */
public class StudentFeesManagementSystem {

    private static final String DATA_FILE = "students.txt";
    private static List<Student> students = new ArrayList<>();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        loadData();
        boolean running = true;

        System.out.println("=========================================");
        System.out.println("   STUDENT FEES MANAGEMENT SYSTEM");
        System.out.println("=========================================");

        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> viewAllStudents();
                case 3 -> searchStudent();
                case 4 -> payFees();
                case 5 -> viewFeeStatus();
                case 6 -> updateStudent();
                case 7 -> deleteStudent();
                case 8 -> {
                    saveData();
                    System.out.println("Data saved. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
        sc.close();
    }

    private static void printMenu() {
        System.out.println("\n----------------- MENU -----------------");
        System.out.println("1. Add Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student by ID");
        System.out.println("4. Pay Fees");
        System.out.println("5. View Fee Status");
        System.out.println("6. Update Student Details");
        System.out.println("7. Delete Student");
        System.out.println("8. Exit");
        System.out.println("-----------------------------------------");
    }

    // ---------------------- Core Operations ----------------------

    private static void addStudent() {
        System.out.println("\n-- Add New Student --");
        int id = readInt("Enter Student ID: ");
        if (findStudentById(id) != null) {
            System.out.println("A student with this ID already exists.");
            return;
        }
        String name = readString("Enter Student Name: ");
        String course = readString("Enter Course: ");
        double totalFees = readDouble("Enter Total Fees Amount: ");

        Student s = new Student(id, name, course, totalFees, 0.0);
        students.add(s);
        saveData();
        System.out.println("Student added successfully!");
    }

    private static void viewAllStudents() {
        System.out.println("\n-- All Students --");
        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }
        printTableHeader();
        for (Student s : students) {
            printStudentRow(s);
        }
    }

    private static void searchStudent() {
        int id = readInt("Enter Student ID to search: ");
        Student s = findStudentById(id);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        printTableHeader();
        printStudentRow(s);
    }

    private static void payFees() {
        int id = readInt("Enter Student ID: ");
        Student s = findStudentById(id);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        double due = s.getTotalFees() - s.getFeesPaid();
        if (due <= 0) {
            System.out.println("This student has already paid all fees.");
            return;
        }
        System.out.printf("Amount Due: %.2f%n", due);
        double amount = readDouble("Enter amount to pay: ");

        if (amount <= 0) {
            System.out.println("Payment amount must be positive.");
            return;
        }
        if (amount > due) {
            System.out.println("Amount exceeds due balance. Only " + due + " will be recorded.");
            amount = due;
        }
        s.setFeesPaid(s.getFeesPaid() + amount);
        saveData();
        System.out.printf("Payment of %.2f recorded successfully.%n", amount);
        System.out.printf("Remaining Due: %.2f%n", s.getTotalFees() - s.getFeesPaid());
    }

    private static void viewFeeStatus() {
        int id = readInt("Enter Student ID: ");
        Student s = findStudentById(id);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        double due = s.getTotalFees() - s.getFeesPaid();
        System.out.println("\n-- Fee Status --");
        System.out.println("Name       : " + s.getName());
        System.out.println("Course     : " + s.getCourse());
        System.out.printf("Total Fees : %.2f%n", s.getTotalFees());
        System.out.printf("Fees Paid  : %.2f%n", s.getFeesPaid());
        System.out.printf("Amount Due : %.2f%n", due);
        System.out.println("Status     : " + (due <= 0 ? "FULLY PAID" : "PENDING"));
    }

    private static void updateStudent() {
        int id = readInt("Enter Student ID to update: ");
        Student s = findStudentById(id);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        System.out.println("Leave blank to keep the current value.");

        String name = readString("Enter new name (" + s.getName() + "): ");
        if (!name.isBlank()) s.setName(name);

        String course = readString("Enter new course (" + s.getCourse() + "): ");
        if (!course.isBlank()) s.setCourse(course);

        String feesStr = readString("Enter new total fees (" + s.getTotalFees() + "): ");
        if (!feesStr.isBlank()) {
            try {
                s.setTotalFees(Double.parseDouble(feesStr));
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount entered. Total fees left unchanged.");
            }
        }
        saveData();
        System.out.println("Student details updated successfully.");
    }

    private static void deleteStudent() {
        int id = readInt("Enter Student ID to delete: ");
        Student s = findStudentById(id);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        students.remove(s);
        saveData();
        System.out.println("Student record deleted successfully.");
    }

    // ---------------------- Helper Methods ----------------------

    private static Student findStudentById(int id) {
        for (Student s : students) {
            if (s.getId() == id) return s;
        }
        return null;
    }

    private static void printTableHeader() {
        System.out.printf("%-6s %-20s %-15s %-12s %-12s %-10s%n",
                "ID", "Name", "Course", "Total Fees", "Fees Paid", "Due");
        System.out.println("--------------------------------------------------------------------------");
    }

    private static void printStudentRow(Student s) {
        double due = s.getTotalFees() - s.getFeesPaid();
        System.out.printf("%-6d %-20s %-15s %-12.2f %-12.2f %-10.2f%n",
                s.getId(), s.getName(), s.getCourse(), s.getTotalFees(), s.getFeesPaid(), due);
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readString(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    // ---------------------- File Persistence ----------------------
    // Format per line: id,name,course,totalFees,feesPaid

    private static void saveData() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_FILE))) {
            for (Student s : students) {
                pw.println(s.getId() + "," + s.getName() + "," + s.getCourse() + ","
                        + s.getTotalFees() + "," + s.getFeesPaid());
            }
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private static void loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length < 5) continue;
                int id = Integer.parseInt(parts[0]);
                String name = parts[1];
                String course = parts[2];
                double totalFees = Double.parseDouble(parts[3]);
                double feesPaid = Double.parseDouble(parts[4]);
                students.add(new Student(id, name, course, totalFees, feesPaid));
            }
        } catch (IOException e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
    }
}

/**
 * Represents a single student record.
 */
class Student {
    private int id;
    private String name;
    private String course;
    private double totalFees;
    private double feesPaid;

    public Student(int id, String name, String course, double totalFees, double feesPaid) {
        this.id = id;
        this.name = name;
        this.course = course;
        this.totalFees = totalFees;
        this.feesPaid = feesPaid;
    }

    public int getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public double getTotalFees() { return totalFees; }
    public void setTotalFees(double totalFees) { this.totalFees = totalFees; }

    public double getFeesPaid() { return feesPaid; }
    public void setFeesPaid(double feesPaid) { this.feesPaid = feesPaid; }
}
