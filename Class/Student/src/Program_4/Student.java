package Program_4;

import java.util.ArrayList;
import java.util.Comparator;

public class Student implements Comparable<Student> {

    /* --- MEMBER VARIABLES --- */

    private final String firstName, lastName;
    private final ArrayList<Integer> gradeList = new ArrayList<>();

    /* --- CONSTRUCTOR --- */

    /**
     * The constructor for the {@code Student} class.
     * @param fName The {@code String} representing the first name for a {@code Student} object.
     * @param lName The {@code String} representing the last name for a {@code Student} object.
     */
    public Student(String fName, String lName) {
        firstName = fName;
        lastName = lName;
    }

    /* --- MEMBER FUNCTIONS --- */

    /**
     * The function {@code addTest()} adds a new entry to {@code gradeList} according to the parameter provided.
     * @param grade The {@code Integer} representing the grade being added to {@code gradeList}.
     */
    public void addTest(Integer grade) {
        gradeList.add(grade);
    }

    /**
     * The function {@code getFullName()} outputs the formatted full name for a {@code Student} object.
     * @return A {@code String} containing "{@code lastName}, {@code firstName}."
     */
    public String getFullName() {
        return lastName + ", " + firstName;
    }

    /**
     * The function {@code getTestCount()} outputs the total amount of entries inside {@code gradeList}.
     * @return The size of {@code gradeList} as an {@code Integer}.
     */
    public Integer getTestCount() {
        return gradeList.size();
    }

    /**
     * The function {@code getAverage()} outputs the average for all entries within {@code gradeList}.
     * The average is found by dividing the sum of all the entries within {@code gradeList}
     * (converted into a {@code Float}) by the total amount of entries within {@code gradeList}
     * (converted into a {@code Float}).
     * @return The average as a {@code Float} with a precision of one decimal place.
     */
    public Float getAverage() {
        Integer sum = 0;
        for (Integer grade : gradeList) sum += grade;
        return (float) sum / (float) gradeList.size();
    }

    /**
     * The function {@code compareTo()} sorts the names of {@code Student} objects in {@code studentList}
     * in alphabetical order. Both {@code String} objects containing the names to be compared are converted
     * into a lower-case form.
     * NOTE: {@code @Override} denotes that the method can override methods defined in the superclass
     * ({@code Student}).
     * @param other The other name to be compared with the current name.
     * @return An {@code Integer} denoting whether the compared {@code String} objects come before or after
     * one another. It returns a negative if {@code fullName1} comes before {@code fullName2}, a positive if
     * {@code fullName1} comes after {@code fullName2}, and a zero if they are equal (i.e. contain the same
     * letters).
     */
    @Override
    public int compareTo(Student other) {
        String fullName1 = this.getFullName().toLowerCase();
        String fullName2 = other.getFullName().toLowerCase();
        return fullName1.compareTo(fullName2);
    }
}

// The class Average implements the Comparator interface for Student.
class Average implements Comparator<Student> {
    /**
     * The function {@code compare} sorts the averages of the {@code Student} objects in {@code studentList}
     * in descending order (highest-to-lowest).
     * @param s1 The first {@code Student} object's average to be compared.
     * @param s2 The second {@code Student} object's average to be compared.
     * @return A {@code Float} denoting whether the compared {@code Student} objects come before or after
     * one another. It returns a negative if {@code s1} comes before {@code s2}, a positive if {@code s1}
     * comes after {@code s2}, and a zero if they are equal.
     */
    public int compare(Student s1, Student s2) {
        return Float.compare(s2.getAverage(), s1.getAverage());
    }
}