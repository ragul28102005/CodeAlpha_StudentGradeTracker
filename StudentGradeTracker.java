
import java.util.ArrayList;
import java.util.Scanner;

class Student {
    String rollNo;
    String name;
    int[] marks;

    Student(String rollNo, String name, int[] marks) {
        this.rollNo = rollNo;
        this.name = name;
        this.marks = marks;
    }

    double getAverage() {
        int total = 0;

        for (int mark : marks) {
            total += mark;
        }

        return (double) total / marks.length;
    }

    int getHighest() {
        int highest = marks[0];

        for (int mark : marks) {
            if (mark > highest) {
                highest = mark;
            }
        }

        return highest;
    }

    int getLowest() {
        int lowest = marks[0];

        for (int mark : marks) {
            if (mark < lowest) {
                lowest = mark;
            }
        }

        return lowest;
    }

    void display() {
        System.out.println("\nRoll Number : " + rollNo);
        System.out.println("Name        : " + name);

        for (int i = 0; i < marks.length; i++) {
            System.out.println("Subject " + (i + 1) + "   : " + marks[i]);
        }

        System.out.printf("Average     : %.2f%n", getAverage());
        System.out.println("Highest     : " + getHighest());
        System.out.println("Lowest      : " + getLowest());
    }
}

public class StudentGradeTracker {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        ArrayList<Student> students = new ArrayList<>();

        int choice;

        do {
            System.out.println("\n===== STUDENT GRADE TRACKER =====");
            System.out.println("1. Add Student");
            System.out.println("2. Display All Students");
            System.out.println("3. Summary Report");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            while (!sc.hasNextInt()) {
                System.out.println("Please enter a valid number!");
                sc.nextLine();
                System.out.print("Enter your choice: ");
            }

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    System.out.print("Enter Roll Number: ");
                    String roll = sc.nextLine();

                    System.out.print("Enter Student Name: ");
                    String name = sc.nextLine();

                    int[] marks = new int[3];

                    for (int i = 0; i < 3; i++) {

                        while (true) {
                            System.out.print("Enter Subject "
                                    + (i + 1) + " Mark (0-100): ");

                            if (sc.hasNextInt()) {
                                marks[i] = sc.nextInt();

                                if (marks[i] >= 0 && marks[i] <= 100) {
                                    break;
                                }
                            } else {
                                sc.next();
                            }

                            System.out.println(
                                "Invalid mark! Enter between 0 and 100.");
                        }
                    }

                    sc.nextLine();

                    students.add(new Student(roll, name, marks));

                    System.out.println("Student added successfully!");
                    break;

                case 2:
                    if (students.isEmpty()) {
                        System.out.println("No student records found.");
                    } else {
                        System.out.println("\n===== STUDENT DETAILS =====");

                        for (Student s : students) {
                            s.display();
                        }
                    }
                    break;

                case 3:
                    if (students.isEmpty()) {
                        System.out.println("No student records found.");
                    } else {
                        int highest = 0;
                        int lowest = 100;
                        double totalAverage = 0;

                        for (Student s : students) {
                            totalAverage += s.getAverage();

                            if (s.getHighest() > highest) {
                                highest = s.getHighest();
                            }

                            if (s.getLowest() < lowest) {
                                lowest = s.getLowest();
                            }
                        }

                        System.out.println("\n===== SUMMARY REPORT =====");

                        System.out.println("Total Students: "
                                + students.size());

                        System.out.printf("Class Average: %.2f%n",
                                totalAverage / students.size());

                        System.out.println("Highest Mark: " + highest);
                        System.out.println("Lowest Mark: " + lowest);
                    }
                    break;

                case 4:
                    System.out.println(
                        "Thank you for using Student Grade Tracker!");
                    break;

                default:
                    System.out.println("Invalid choice! Try again.");
            }

        } while (choice != 4);

        sc.close();
    }
}
