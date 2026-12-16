package riskradar;

/** A student's profile (one row of the student table). */
public class Student {
    public final String regNo;
    public final String name;
    public final String department;
    public final int semester;

    public Student(String regNo, String name, String department, int semester) {
        this.regNo = regNo;
        this.name = name;
        this.department = department;
        this.semester = semester;
    }
}
