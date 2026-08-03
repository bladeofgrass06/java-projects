package Program_3;

import java.util.ArrayList;

public class Student {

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
     * @return Returns a {@code String} containing "{@code lastName}, {@code firstName}."
     */
    public String getFullName() {
        return lastName + ", " + firstName;
    }

    /**
     * The function {@code getTestCount()} outputs the total amount of entries inside {@code gradeList}.
     * @return Returns the size of {@code gradeList} as an {@code Integer}.
     */
    public Integer getTestCount() {
        return gradeList.size();
    }

    /**
     * The function {@code getAverage()} outputs the average for all entries within {@code gradeList}.
     * The average is found by dividing the sum of all the entries within {@code gradeList}
     * (converted into a {@code Float}) by the total amount of entries within {@code gradeList}
     * (converted into a {@code Float}).
     * @return Returns the average as a {@code Float} with a precision of one decimal place.
     */
    public String getAverage() {
        Integer sum = 0;
        for (Integer grade : gradeList) sum += grade;
        Float average = (float) sum / (float) gradeList.size();
        return String.format("%.1f", average);
    }

    /**
     * The function {@code displayData()} outputs a formatted version of the data within a {@code Student} object.
     * It includes the last name and first name, the total amount of tests, and the average grade.
     * @return Returns a {@code String} containing the formatted data for a given {@code Student} object.
     */
    public String formatData() {
        return getFullName() + " has " + getTestCount() + " grades and has an average of " + getAverage();
    }
}