package service;

import java.util.ArrayList;
import model.Student;

public class StudentService {

    private ArrayList<Student> students = new ArrayList<>();

    // Constructor: adds sample students when the service is created
    public StudentService() {
        students.add(new Student("252-35-001", "Rahim Uddin",
                "rahim@example.com", "CSE", "01711111111"));
        students.add(new Student("252-35-002", "Karim Hasan",
                "karim@example.com", "CSE", "01822222222"));
        students.add(new Student("252-35-003", "Nusrat Jahan",
                "nusrat@example.com", "EEE", "01933333333"));
        students.add(new Student("252-35-004", "Sadia Akter",
                "sadia@example.com", "BBA", "01544444444"));
        students.add(new Student("252-35-005", "Tanvir Ahmed",
                "tanvir@example.com", "CSE", "01655555555"));
    }

    // Add a student. Returns false if the ID already exists
    public boolean addStudent(Student student) {
        if (searchStudent(student.getStudentId()) != null) {
            return false;
        }
        students.add(student);
        return true;
    }

    public ArrayList<Student> getAllStudents() {
        return students;
    }

    // Find a student by ID. Returns null if not found
    public Student searchStudent(String id) {
        for (Student s : students) {
            if (s.getStudentId().equalsIgnoreCase(id)) {
                return s;
            }
        }
        return null;
    }

    // Update a student's details. Returns false if not found
    public boolean updateStudent(String id, String name,
                                 String email, String department,
                                 String phone) {
        Student s = searchStudent(id);
        if (s != null) {
            s.setName(name);
            s.setEmail(email);
            s.setDepartment(department);
            s.setPhone(phone);
            return true;
        }
        return false;
    }

    // Delete a student by ID. Returns false if not found
    public boolean deleteStudent(String id) {
        Student s = searchStudent(id);
        if (s != null) {
            students.remove(s);
            return true;
        }
        return false;
    }

    public int getTotalStudents() {
        return students.size();
    }
}