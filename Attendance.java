package model;

import java.time.LocalDate;

public class Attendance {

    private int attendanceId;
    private String studentId;
    private String studentName;
    private LocalDate attendanceDate;
    private String status;

    public Attendance(int attendanceId, String studentId,
                      String studentName, LocalDate attendanceDate,
                      String status) {
        this.attendanceId = attendanceId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.attendanceDate = attendanceDate;
        this.status = status;
    }

    public int getAttendanceId() {
        return attendanceId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void displayAttendance() {
        System.out.println("Attendance ID: " + attendanceId);
        System.out.println("Student ID: " + studentId);
        System.out.println("Student Name: " + studentName);
        System.out.println("Date: " + attendanceDate);
        System.out.println("Status: " + status);
    }
}
