package Program_4;

import java.util.Scanner;
import java.util.ArrayList;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Collections;

public class StudentTester {
    public static void print(ArrayList<Student> list) {
        System.out.println("Student Name         No. of Grades   Average ");
        System.out.println("---------------------------------------------");
        for (Student student : list) {
            System.out.printf("%17s :       %-8d   %7s \n",
                    student.getFullName(), student.getTestCount(), String.format("%.2f", student.getAverage()));
        }
    }

    static void main(String[] args) {
        // Scanner object created to catch user input
        Scanner input = new Scanner(System.in);
        ArrayList<Student> studentList = new ArrayList<>();

        System.out.println("\nEnter the filename with your student data: ");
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

        System.out.printf("There were %d Students found in this file.\n", studentList.size());

        // Sorts and prints the names of studentList in alphabetical order using Comparable
        Collections.sort(studentList);
        System.out.println("\nSorted By Name:\n");
        print(studentList);

        // Sorts and prints the average of studentList in descending order using Comparator
        studentList.sort(new Average());
        System.out.println("\nSorted By Average:\n");
        print(studentList);
        System.out.println();
    }
}