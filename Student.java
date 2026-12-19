package model;

public class Student extends Person {

    private String studentId;
    private String department;
    private String phone;

    public Student(String studentId, String name,
                   String email, String department,
                   String phone) {
        super(name, email);
        this.studentId = studentId;
        this.department = department;
        this.phone = phone;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getDepartment() {
        return department;
    }

    public String getPhone() {
        return phone;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    @Override
    public void displayDetails() {
        System.out.println("Student ID: " + studentId);
        System.out.println("Name: " + getName());
        System.out.println("Email: " + getEmail());
        System.out.println("Department: " + department);
        System.out.println("Phone: " + phone);
    }
}