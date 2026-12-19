package service;

import java.time.LocalDate;
import java.util.ArrayList;
import model.Attendance;

public class AttendanceService {

    private ArrayList<Attendance> attendanceList = new ArrayList<>();
    private int nextId = 1;

    // Constructor: adds sample attendance records
    public AttendanceService() {
        markAttendance("252-35-001", "Rahim Uddin",
                LocalDate.of(2026, 12, 14), "Present");
        markAttendance("252-35-002", "Karim Hasan",
                LocalDate.of(2026, 12, 14), "Absent");
        markAttendance("252-35-003", "Nusrat Jahan",
                LocalDate.of(2026, 12, 14), "Present");
        markAttendance("252-35-001", "Rahim Uddin",
                LocalDate.of(2026, 12, 15), "Late");
        markAttendance("252-35-002", "Karim Hasan",
                LocalDate.of(2026, 12, 15), "Present");
        markAttendance("252-35-003", "Nusrat Jahan",
                LocalDate.of(2026, 12, 15), "Present");
        markAttendance("252-35-004", "Sadia Akter",
                LocalDate.of(2026, 12, 15), "Absent");
        markAttendance("252-35-005", "Tanvir Ahmed",
                LocalDate.of(2026, 12, 15), "Present");
    }

    // Mark attendance. Returns false if this student already has
    // a record on the same date
    public boolean markAttendance(String studentId, String studentName,
                                  LocalDate date, String status) {
        if (findByStudentAndDate(studentId, date) != null) {
            return false;
        }
        Attendance attendance = new Attendance(
                nextId, studentId, studentName, date, status);
        attendanceList.add(attendance);
        nextId++;
        return true;
    }

    public ArrayList<Attendance> getAllAttendance() {
        return attendanceList;
    }

    // Find one record by Attendance ID. Returns null if not found
    public Attendance searchByAttendanceId(int id) {
        for (Attendance a : attendanceList) {
            if (a.getAttendanceId() == id) {
                return a;
            }
        }
        return null;
    }

    // Find all records of one student
    public ArrayList<Attendance> searchByStudentId(String studentId) {
        ArrayList<Attendance> result = new ArrayList<>();
        for (Attendance a : attendanceList) {
            if (a.getStudentId().equalsIgnoreCase(studentId)) {
                result.add(a);
            }
        }
        return result;
    }

    // Find all records of one date
    public ArrayList<Attendance> searchByDate(LocalDate date) {
        ArrayList<Attendance> result = new ArrayList<>();
        for (Attendance a : attendanceList) {
            if (a.getAttendanceDate().equals(date)) {
                result.add(a);
            }
        }
        return result;
    }

    // Find the record of a student on a date. Used for duplicate check
    public Attendance findByStudentAndDate(String studentId,
                                           LocalDate date) {
        for (Attendance a : attendanceList) {
            if (a.getStudentId().equalsIgnoreCase(studentId)
                    && a.getAttendanceDate().equals(date)) {
                return a;
            }
        }
        return null;
    }

    // Update date and status of a record.
    // Returns false if the record is not found, or if the new date
    // would create a duplicate for the same student
    public boolean updateAttendance(int id, LocalDate date,
                                    String status) {
        Attendance a = searchByAttendanceId(id);
        if (a == null) {
            return false;
        }

        Attendance existing = findByStudentAndDate(a.getStudentId(), date);
        if (existing != null && existing.getAttendanceId() != id) {
            return false;
        }

        a.setAttendanceDate(date);
        a.setStatus(status);
        return true;
    }

    // Delete a record by Attendance ID. Returns false if not found
    public boolean deleteAttendance(int id) {
        Attendance a = searchByAttendanceId(id);
        if (a != null) {
            attendanceList.remove(a);
            return true;
        }
        return false;
    }

    // ---------- Summary methods ----------

    public int getTotalRecords() {
        return attendanceList.size();
    }

    public int getTotalPresent() {
        return countByStatus("Present");
    }

    public int getTotalAbsent() {
        return countByStatus("Absent");
    }

    public int getTotalLate() {
        return countByStatus("Late");
    }

    private int countByStatus(String status) {
        int count = 0;
        for (Attendance a : attendanceList) {
            if (a.getStatus().equalsIgnoreCase(status)) {
                count++;
            }
        }
        return count;
    }
}