public class Student implements Comparable<Student> {
    private String name;
    private String studentId;
    private double[] grades;

    /**
     * Constructor for Student
     * @param name Name of the student
     * @param studentId ID of the student
     * @param grades Array of 5 grades (Math, Science, English, History, CS)
     */
    public Student(String name, String studentId, double[] grades) {
        this.name = name;
        this.studentId = studentId;
        this.grades = grades;
    }

    public String getName() {
        return name;
    }

    public String getStudentId() {
        return studentId;
    }

    public double[] getGrades() {
        return grades;
    }

    /**
     * Calculates the average score across all subjects
     * @return Average score
     */
    public double getAverage() {
        double sum = 0;
        for (double grade : grades) {
            sum += grade;
        }
        return sum / grades.length;
    }

    /**
     * Finds the highest score among the subjects
     * @return Highest score
     */
    public double getHighest() {
        double max = grades[0];
        for (double grade : grades) {
            if (grade > max) {
                max = grade;
            }
        }
        return max;
    }

    /**
     * Finds the lowest score among the subjects
     * @return Lowest score
     */
    public double getLowest() {
        double min = grades[0];
        for (double grade : grades) {
            if (grade < min) {
                min = grade;
            }
        }
        return min;
    }

    /**
     * Determines the letter grade based on the average score
     * @return Letter grade (A, B, C, D, F)
     */
    public char getLetterGrade() {
        double avg = getAverage();
        if (avg >= 90) return 'A';
        if (avg >= 80) return 'B';
        if (avg >= 70) return 'C';
        if (avg >= 60) return 'D';
        return 'F';
    }

    /**
     * Compares students by average score in descending order (for sorting)
     */
    @Override
    public int compareTo(Student other) {
        return Double.compare(other.getAverage(), this.getAverage());
    }

    /**
     * Returns a formatted string representation of the student's record
     */
    @Override
    public String toString() {
        // Format grades to avoid decimal places if they are whole numbers
        return String.format("%-7s %-15s %-5.0f %-4.0f %-4.0f %-4.0f %-4.0f %-6.1f %c", 
            studentId, 
            name.length() > 15 ? name.substring(0, 15) : name, 
            grades[0], grades[1], grades[2], grades[3], grades[4], 
            getAverage(), 
            getLetterGrade());
    }
}
