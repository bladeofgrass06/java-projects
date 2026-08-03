package Program_3;

import java.util.Scanner;
import java.util.ArrayList;
import java.io.File;
import java.io.FileNotFoundException;

public class StudentTester {
    static void main(String[] args) {
        // Scanner object created to catch user input
        Scanner input = new Scanner(System.in);
        ArrayList<Student> studentList = new ArrayList<>();

        System.out.println("\nEnter the name of the input data file: ");
        File file = new File(input.nextLine());
        input.close(); // Frees resources from Scanner

        // Scanner created to catch file data
        try (Scanner data = new Scanner(file)) {
            System.out.println("\nFile opened successfully!\n");
            while (data.hasNextLine()) {
                // The first two blocks of data within the file are inputted as the firstName and LastName
                String firstName = data.next();
                String lastName = data.next();
                // A new Student object is created and added to a list
                Student student = new Student(firstName, lastName);
                studentList.add(student);
                while (data.hasNextInt()) {
                    // The remaining blocks of data are inputted as grades until the line ends
                    student.addTest(data.nextInt());
                }
            }
        } catch (FileNotFoundException e) {
            // Error prints when the file is missing
            System.err.println("\nError: File not found!\n");
            System.exit(0);
        }

        System.out.printf("The student list from the data file contains %d student entries.\n", studentList.size());
        System.out.println("\nThe students are:");
        // Iterates through the list containing Student objects and displays their data
        for (Student student : studentList) {
            System.out.println(student.formatData());
        }
        System.out.println();
    }
}