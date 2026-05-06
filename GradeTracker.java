import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class GradeTracker {
    // Shared state
    private static ArrayList<Student> students = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);
    private static final String[] SUBJECTS = {"Math", "Science", "English", "History", "CS"};

    // ANSI escape codes for color formatting
    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN = "\u001B[36m";

    public static void main(String[] args) {
        System.out.println(CYAN + "Welcome to the Student Grade Tracker!" + RESET);
        inputStudents();
        showMenu();
    }

    /**
     * Main method to handle multiple students' input
     */
    private static void inputStudents() {
        int numStudents = 0;
        boolean validNum = false;

        while (!validNum) {
            System.out.print("How many students do you want to enter? ");
            try {
                numStudents = Integer.parseInt(scanner.nextLine());
                if (numStudents > 0) {
                    validNum = true;
                } else {
                    System.out.println(RED + "Please enter a number greater than 0." + RESET);
                }
            } catch (NumberFormatException e) {
                System.out.println(RED + "Invalid input. Please enter a valid integer." + RESET);
            }
        }

        for (int i = 0; i < numStudents; i++) {
            System.out.println("\n--- Entering details for Student " + (i + 1) + " ---");
            addSingleStudent();
        }
    }

    /**
     * Prompts for and adds a single student
     */
    private static void addSingleStudent() {
        System.out.print("Student Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Student ID (e.g., S001): ");
        String studentId = scanner.nextLine().trim();

        double[] grades = new double[5];
        for (int j = 0; j < SUBJECTS.length; j++) {
            boolean validGrade = false;
            while (!validGrade) {
                System.out.print("Enter grade for " + SUBJECTS[j] + " (0-100): ");
                try {
                    double grade = Double.parseDouble(scanner.nextLine());
                    if (grade >= 0.0 && grade <= 100.0) {
                        grades[j] = grade;
                        validGrade = true;
                    } else {
                        System.out.println(RED + "Invalid grade! Must be between 0.0 and 100.0." + RESET);
                    }
                } catch (NumberFormatException e) {
                    System.out.println(RED + "Invalid input. Please enter a numerical grade." + RESET);
                }
            }
        }

        students.add(new Student(name, studentId, grades));
        System.out.println(GREEN + "Student added successfully!" + RESET);
    }

    /**
     * Displays the interactive menu
     */
    private static void showMenu() {
        boolean exit = false;
        while (!exit) {
            System.out.println("\n" + CYAN + "================ MENU ================" + RESET);
            System.out.println("1. View Full Report");
            System.out.println("2. Search Student by Name");
            System.out.println("3. Search Student by ID");
            System.out.println("4. Add New Student");
            System.out.println("5. View Top 3 Performers");
            System.out.println("6. Save Report to File");
            System.out.println("7. Save Report to HTML");
            System.out.println("8. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    displayReport();
                    break;
                case "2":
                    searchByName();
                    break;
                case "3":
                    searchById();
                    break;
                case "4":
                    addSingleStudent();
                    break;
                case "5":
                    getTopPerformers();
                    break;
                case "6":
                    saveReportToFile();
                    break;
                case "7":
                    saveReportToHtml();
                    break;
                case "8":
                    exit = true;
                    System.out.println(GREEN + "Thank you for using the Student Grade Tracker! Goodbye." + RESET);
                    break;
                default:
                    System.out.println(RED + "Invalid option. Please try again." + RESET);
            }
        }
    }

    /**
     * Displays the formatted summary report
     */
    private static void displayReport() {
        if (students.isEmpty()) {
            System.out.println(YELLOW + "No students to display." + RESET);
            return;
        }

        // Sort students by average descending before displaying
        Collections.sort(students);

        System.out.println("\n============================================================");
        System.out.println("           STUDENT GRADE TRACKER - SUMMARY REPORT");
        System.out.println("============================================================");
        System.out.println("ID      Name            Math  Sci  Eng  His  CS   Avg    Grade");
        System.out.println("------------------------------------------------------------");

        for (Student student : students) {
            char grade = student.getLetterGrade();
            String formattedString = String.format("%-7s %-15s %-5.0f %-4.0f %-4.0f %-4.0f %-4.0f %-6.1f", 
                student.getStudentId(), 
                truncateName(student.getName()), 
                student.getGrades()[0], student.getGrades()[1], student.getGrades()[2], 
                student.getGrades()[3], student.getGrades()[4], 
                student.getAverage());
            
            // Color code the letter grade
            String gradeColor = (grade == 'A') ? GREEN : (grade == 'F') ? RED : (grade == 'B') ? CYAN : YELLOW;
            System.out.println(formattedString + " " + gradeColor + grade + RESET);
        }

        System.out.println("------------------------------------------------------------");
        getClassStats();
        System.out.println("============================================================");
    }

    /**
     * Calculates and displays class-wide statistics
     */
    private static void getClassStats() {
        if (students.isEmpty()) return;

        double totalAverageSum = 0;
        Student topStudent = students.get(0);
        Student lowestStudent = students.get(0);
        int[] gradeCounts = new int[5]; // A, B, C, D, F

        for (Student student : students) {
            double avg = student.getAverage();
            totalAverageSum += avg;

            if (avg > topStudent.getAverage()) {
                topStudent = student;
            }
            if (avg < lowestStudent.getAverage()) {
                lowestStudent = student;
            }

            char letter = student.getLetterGrade();
            switch (letter) {
                case 'A': gradeCounts[0]++; break;
                case 'B': gradeCounts[1]++; break;
                case 'C': gradeCounts[2]++; break;
                case 'D': gradeCounts[3]++; break;
                case 'F': gradeCounts[4]++; break;
            }
        }

        double classAverage = totalAverageSum / students.size();

        System.out.println("CLASS STATISTICS:");
        System.out.printf("  Class Average     : %.1f\n", classAverage);
        System.out.printf("  Top Performer     : %s (%.1f)\n", topStudent.getName(), topStudent.getAverage());
        System.out.printf("  Lowest Performer  : %s (%.1f)\n", lowestStudent.getName(), lowestStudent.getAverage());
        System.out.printf("  Grade Distribution: A:%d  B:%d  C:%d  D:%d  F:%d\n", 
                gradeCounts[0], gradeCounts[1], gradeCounts[2], gradeCounts[3], gradeCounts[4]);
    }

    /**
     * Searches for a student by their exact or partial name
     */
    private static void searchByName() {
        System.out.print("Enter student name to search: ");
        String searchStr = scanner.nextLine().toLowerCase();
        boolean found = false;

        for (Student student : students) {
            if (student.getName().toLowerCase().contains(searchStr)) {
                if (!found) {
                    printHeader();
                    found = true;
                }
                printStudentRow(student);
            }
        }

        if (!found) {
            System.out.println(YELLOW + "No student found matching that name." + RESET);
        }
    }

    /**
     * Searches for a student by their exact ID
     */
    private static void searchById() {
        System.out.print("Enter student ID to search: ");
        String searchId = scanner.nextLine();
        boolean found = false;

        for (Student student : students) {
            if (student.getStudentId().equalsIgnoreCase(searchId)) {
                printHeader();
                printStudentRow(student);
                found = true;
                break;
            }
        }

        if (!found) {
            System.out.println(YELLOW + "No student found with ID: " + searchId + RESET);
        }
    }

    /**
     * Displays the top 3 performing students in the class
     */
    private static void getTopPerformers() {
        if (students.isEmpty()) {
            System.out.println(YELLOW + "No students to display." + RESET);
            return;
        }

        // Sort just in case it wasn't sorted recently
        Collections.sort(students);
        
        System.out.println("\n" + GREEN + "--- Top Performers ---" + RESET);
        printHeader();
        
        int limit = Math.min(3, students.size());
        for (int i = 0; i < limit; i++) {
            printStudentRow(students.get(i));
        }
    }

    /**
     * Saves the summary report to a .txt file
     */
    private static void saveReportToFile() {
        if (students.isEmpty()) {
            System.out.println(YELLOW + "No students to save." + RESET);
            return;
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter("SummaryReport.txt"))) {
            Collections.sort(students);
            
            writer.println("============================================================");
            writer.println("           STUDENT GRADE TRACKER - SUMMARY REPORT");
            writer.println("============================================================");
            writer.println("ID      Name            Math  Sci  Eng  His  CS   Avg    Grade");
            writer.println("------------------------------------------------------------");

            for (Student student : students) {
                writer.println(student.toString());
            }

            writer.println("------------------------------------------------------------");
            
            // Calculate stats for file writing
            double totalAverageSum = 0;
            Student topStudent = students.get(0);
            Student lowestStudent = students.get(0);
            int[] gradeCounts = new int[5];

            for (Student student : students) {
                double avg = student.getAverage();
                totalAverageSum += avg;
                if (avg > topStudent.getAverage()) topStudent = student;
                if (avg < lowestStudent.getAverage()) lowestStudent = student;

                switch (student.getLetterGrade()) {
                    case 'A': gradeCounts[0]++; break;
                    case 'B': gradeCounts[1]++; break;
                    case 'C': gradeCounts[2]++; break;
                    case 'D': gradeCounts[3]++; break;
                    case 'F': gradeCounts[4]++; break;
                }
            }

            double classAverage = totalAverageSum / students.size();
            writer.println("CLASS STATISTICS:");
            writer.printf("  Class Average     : %.1f\n", classAverage);
            writer.printf("  Top Performer     : %s (%.1f)\n", topStudent.getName(), topStudent.getAverage());
            writer.printf("  Lowest Performer  : %s (%.1f)\n", lowestStudent.getName(), lowestStudent.getAverage());
            writer.printf("  Grade Distribution: A:%d  B:%d  C:%d  D:%d  F:%d\n", 
                    gradeCounts[0], gradeCounts[1], gradeCounts[2], gradeCounts[3], gradeCounts[4]);
            writer.println("============================================================");

            System.out.println(GREEN + "Report successfully saved to SummaryReport.txt!" + RESET);
        } catch (IOException e) {
            System.out.println(RED + "An error occurred while saving the report: " + e.getMessage() + RESET);
        }
    }

    /**
     * Saves the summary report to an .html file
     */
    private static void saveReportToHtml() {
        if (students.isEmpty()) {
            System.out.println(YELLOW + "No students to save." + RESET);
            return;
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter("SummaryReport.html"))) {
            Collections.sort(students);
            
            writer.println("<!DOCTYPE html>");
            writer.println("<html>");
            writer.println("<head>");
            writer.println("<title>Student Grade Tracker - Summary Report</title>");
            writer.println("<style>");
            writer.println("body { font-family: Arial, sans-serif; margin: 20px; }");
            writer.println("table { width: 100%; border-collapse: collapse; margin-bottom: 20px; }");
            writer.println("th, td { border: 1px solid #dddddd; text-align: left; padding: 8px; }");
            writer.println("th { background-color: #f2f2f2; }");
            writer.println(".grade-A { color: green; font-weight: bold; }");
            writer.println(".grade-B { color: #007bff; font-weight: bold; }");
            writer.println(".grade-C { color: orange; font-weight: bold; }");
            writer.println(".grade-D { color: #ff8c00; font-weight: bold; }");
            writer.println(".grade-F { color: red; font-weight: bold; }");
            writer.println(".stats { background-color: #f9f9f9; padding: 15px; border: 1px solid #ddd; }");
            writer.println("</style>");
            writer.println("</head>");
            writer.println("<body>");
            writer.println("<h2>Student Grade Tracker - Summary Report</h2>");
            
            writer.println("<table>");
            writer.println("<tr><th>ID</th><th>Name</th><th>Math</th><th>Sci</th><th>Eng</th><th>His</th><th>CS</th><th>Avg</th><th>Grade</th></tr>");

            for (Student student : students) {
                String gradeClass = "grade-" + student.getLetterGrade();
                writer.printf("<tr><td>%s</td><td>%s</td><td>%.0f</td><td>%.0f</td><td>%.0f</td><td>%.0f</td><td>%.0f</td><td>%.1f</td><td class=\"%s\">%c</td></tr>\n",
                    student.getStudentId(), student.getName(),
                    student.getGrades()[0], student.getGrades()[1], student.getGrades()[2],
                    student.getGrades()[3], student.getGrades()[4],
                    student.getAverage(), gradeClass, student.getLetterGrade());
            }
            writer.println("</table>");

            // Calculate stats for file writing
            double totalAverageSum = 0;
            Student topStudent = students.get(0);
            Student lowestStudent = students.get(0);
            int[] gradeCounts = new int[5];

            for (Student student : students) {
                double avg = student.getAverage();
                totalAverageSum += avg;
                if (avg > topStudent.getAverage()) topStudent = student;
                if (avg < lowestStudent.getAverage()) lowestStudent = student;

                switch (student.getLetterGrade()) {
                    case 'A': gradeCounts[0]++; break;
                    case 'B': gradeCounts[1]++; break;
                    case 'C': gradeCounts[2]++; break;
                    case 'D': gradeCounts[3]++; break;
                    case 'F': gradeCounts[4]++; break;
                }
            }

            double classAverage = totalAverageSum / students.size();
            writer.println("<div class=\"stats\">");
            writer.println("<h3>Class Statistics:</h3>");
            writer.printf("<p><strong>Class Average:</strong> %.1f</p>\n", classAverage);
            writer.printf("<p><strong>Top Performer:</strong> %s (%.1f)</p>\n", topStudent.getName(), topStudent.getAverage());
            writer.printf("<p><strong>Lowest Performer:</strong> %s (%.1f)</p>\n", lowestStudent.getName(), lowestStudent.getAverage());
            writer.printf("<p><strong>Grade Distribution:</strong> A:%d B:%d C:%d D:%d F:%d</p>\n", 
                    gradeCounts[0], gradeCounts[1], gradeCounts[2], gradeCounts[3], gradeCounts[4]);
            writer.println("</div>");
            
            writer.println("</body>");
            writer.println("</html>");

            System.out.println(GREEN + "Report successfully saved to SummaryReport.html!" + RESET);
        } catch (IOException e) {
            System.out.println(RED + "An error occurred while saving the HTML report: " + e.getMessage() + RESET);
        }
    }

    // --- Helper Methods ---

    private static void printHeader() {
        System.out.println("ID      Name            Math  Sci  Eng  His  CS   Avg    Grade");
        System.out.println("------------------------------------------------------------");
    }

    private static void printStudentRow(Student student) {
        char grade = student.getLetterGrade();
        String gradeColor = (grade == 'A') ? GREEN : (grade == 'F') ? RED : (grade == 'B') ? CYAN : YELLOW;
        
        String formattedString = String.format("%-7s %-15s %-5.0f %-4.0f %-4.0f %-4.0f %-4.0f %-6.1f", 
            student.getStudentId(), 
            truncateName(student.getName()), 
            student.getGrades()[0], student.getGrades()[1], student.getGrades()[2], 
            student.getGrades()[3], student.getGrades()[4], 
            student.getAverage());
            
        System.out.println(formattedString + " " + gradeColor + grade + RESET);
    }
    
    private static String truncateName(String name) {
        return name.length() > 15 ? name.substring(0, 15) : name;
    }
}
