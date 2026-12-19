package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import model.Attendance;
import model.Student;
import service.AttendanceService;
import service.StudentService;

public class AttendanceManagementGUI extends JFrame {

    // Theme colors
    private static final Color DARK_BLUE = new Color(0, 51, 102);
    private static final Color LIGHT_BLUE = new Color(225, 240, 255);
    private static final Color BUTTON_BLUE = new Color(0, 102, 204);

    // Services
    private StudentService studentService;
    private AttendanceService attendanceService;

    // Tabs
    private JTabbedPane tabbedPane;

    // Dashboard labels
    private JLabel lblTotalStudents;
    private JLabel lblTotalRecords;
    private JLabel lblTotalPresent;
    private JLabel lblTotalAbsent;
    private JLabel lblTotalLate;

    // Student Management components
    private JTextField txtStudentId;
    private JTextField txtStudentName;
    private JTextField txtDepartment;
    private JTextField txtEmail;
    private JTextField txtPhone;
    private JTable studentTable;
    private DefaultTableModel studentTableModel;

    // Attendance Management components
    private JTextField txtAttendanceId;
    private JTextField txtAttStudentId;
    private JTextField txtAttStudentName;
    private JTextField txtAttDate;
    private JComboBox<String> cmbStatus;
    private JTable attendanceTable;
    private DefaultTableModel attendanceTableModel;

    // Attendance Records components
    private JTextField txtSearchStudentId;
    private JTextField txtSearchDate;
    private JTable recordsTable;
    private DefaultTableModel recordsTableModel;
    private JLabel lblRecordCount;

    public AttendanceManagementGUI() {
        studentService = new StudentService();
        attendanceService = new AttendanceService();

        setTitle("ATTENDANCE MANAGEMENT SYSTEM");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel heading = new JLabel(
                "ATTENDANCE MANAGEMENT SYSTEM",
                SwingConstants.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(DARK_BLUE);
        mainPanel.add(heading, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));
        tabbedPane.addTab("Dashboard", createDashboardPanel());
        tabbedPane.addTab("Student Management", createStudentPanel());
        tabbedPane.addTab("Attendance Management", createAttendancePanel());
        tabbedPane.addTab("Attendance Records", createRecordsPanel());

        // When the user changes the tab, refresh the numbers and the records
        tabbedPane.addChangeListener(e -> {
            refreshDashboard();
            refreshAttendanceTable();
            refreshRecordsTable();
        });

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        add(mainPanel);

        refreshDashboard();
        setVisible(true);
    }

    // ---------- Dashboard ----------

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 20));
        panel.setBackground(LIGHT_BLUE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Attendance Summary");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(DARK_BLUE);
        panel.add(title, BorderLayout.NORTH);

        lblTotalStudents = new JLabel("0", SwingConstants.CENTER);
        lblTotalRecords = new JLabel("0", SwingConstants.CENTER);
        lblTotalPresent = new JLabel("0", SwingConstants.CENTER);
        lblTotalAbsent = new JLabel("0", SwingConstants.CENTER);
        lblTotalLate = new JLabel("0", SwingConstants.CENTER);

        JPanel cardPanel = new JPanel(new GridLayout(1, 5, 15, 15));
        cardPanel.setBackground(LIGHT_BLUE);
        cardPanel.add(createCard("Total Students", lblTotalStudents));
        cardPanel.add(createCard("Total Records", lblTotalRecords));
        cardPanel.add(createCard("Total Present", lblTotalPresent));
        cardPanel.add(createCard("Total Absent", lblTotalAbsent));
        cardPanel.add(createCard("Total Late", lblTotalLate));

        // Keep the cards at a fixed height at the top
        JPanel cardWrapper = new JPanel(new BorderLayout());
        cardWrapper.setBackground(LIGHT_BLUE);
        cardWrapper.add(cardPanel, BorderLayout.NORTH);
        cardPanel.setPreferredSize(new Dimension(0, 150));
        panel.add(cardWrapper, BorderLayout.CENTER);

        JButton btnRefresh = createButton("Refresh Summary");
        btnRefresh.addActionListener(e -> refreshDashboard());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(LIGHT_BLUE);
        bottomPanel.add(btnRefresh);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    // One summary card: a small title on top and a big number below
    private JPanel createCard(String titleText, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(DARK_BLUE, 2));

        JLabel lblTitle = new JLabel(titleText, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitle.setForeground(DARK_BLUE);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(15, 5, 0, 5));

        valueLabel.setFont(new Font("Arial", Font.BOLD, 44));
        valueLabel.setForeground(BUTTON_BLUE);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // Reads the numbers from the services and shows them on the cards
    private void refreshDashboard() {
        lblTotalStudents.setText(
                String.valueOf(studentService.getTotalStudents()));
        lblTotalRecords.setText(
                String.valueOf(attendanceService.getTotalRecords()));
        lblTotalPresent.setText(
                String.valueOf(attendanceService.getTotalPresent()));
        lblTotalAbsent.setText(
                String.valueOf(attendanceService.getTotalAbsent()));
        lblTotalLate.setText(
                String.valueOf(attendanceService.getTotalLate()));
    }

    // ---------- Student Management tab ----------

    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BLUE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 20));
        formPanel.setBackground(Color.WHITE);
        TitledBorderHelper.apply(formPanel, "Student Information");

        txtStudentId = new JTextField();
        txtStudentName = new JTextField();
        txtDepartment = new JTextField();
        txtEmail = new JTextField();
        txtPhone = new JTextField();

        formPanel.add(createFormLabel("Student ID:"));
        formPanel.add(txtStudentId);
        formPanel.add(createFormLabel("Student Name:"));
        formPanel.add(txtStudentName);
        formPanel.add(createFormLabel("Department:"));
        formPanel.add(txtDepartment);
        formPanel.add(createFormLabel("Email:"));
        formPanel.add(txtEmail);
        formPanel.add(createFormLabel("Phone Number:"));
        formPanel.add(txtPhone);

        // Keep the form at the top of the left side
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(LIGHT_BLUE);
        leftPanel.setPreferredSize(new Dimension(380, 0));
        leftPanel.add(formPanel, BorderLayout.NORTH);
        panel.add(leftPanel, BorderLayout.WEST);

        // Table
        String[] columns = {
                "Student ID", "Name", "Department", "Email", "Phone"
        };
        studentTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(studentTableModel);
        styleTable(studentTable);

        JScrollPane scrollPane = new JScrollPane(studentTable);
        TitledBorderHelper.apply(scrollPane, "Student Records");
        panel.add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(1, 6, 10, 10));
        buttonPanel.setBackground(LIGHT_BLUE);

        JButton btnAdd = createButton("Add Student");
        JButton btnSearch = createButton("Search");
        JButton btnUpdate = createButton("Update");
        JButton btnDelete = createButton("Delete");
        JButton btnShowAll = createButton("Show All");
        JButton btnClear = createButton("Clear");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnShowAll);
        buttonPanel.add(btnClear);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Event handling
        btnAdd.addActionListener(e -> addStudent());
        btnSearch.addActionListener(e -> searchStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnShowAll.addActionListener(e -> showAllStudents());
        btnClear.addActionListener(e -> clearStudentFields());

        // Row click loads data into the form
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedStudent();
            }
        });

        refreshStudentTable();
        return panel;
    }

    private void addStudent() {
        if (!validateStudentFields()) {
            return;
        }

        String id = txtStudentId.getText().trim();
        String name = txtStudentName.getText().trim();
        String department = txtDepartment.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        Student student = new Student(id, name, email, department, phone);
        boolean added = studentService.addStudent(student);

        if (added) {
            refreshStudentTable();
            refreshDashboard();
            JOptionPane.showMessageDialog(this,
                    "Student added successfully!");
            clearStudentFields();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Student ID already exists!");
        }
    }

    private void searchStudent() {
        String id = txtStudentId.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter Student ID.");
            return;
        }

        Student student = studentService.searchStudent(id);

        if (student != null) {
            txtStudentId.setText(student.getStudentId());
            txtStudentName.setText(student.getName());
            txtDepartment.setText(student.getDepartment());
            txtEmail.setText(student.getEmail());
            txtPhone.setText(student.getPhone());
            JOptionPane.showMessageDialog(this,
                    "Student found successfully!");
        } else {
            JOptionPane.showMessageDialog(this,
                    "Student not found!");
        }
    }

    private void updateStudent() {
        if (!validateStudentFields()) {
            return;
        }

        String id = txtStudentId.getText().trim();
        String name = txtStudentName.getText().trim();
        String department = txtDepartment.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        boolean updated = studentService.updateStudent(
                id, name, email, department, phone);

        if (updated) {
            refreshStudentTable();
            JOptionPane.showMessageDialog(this,
                    "Student updated successfully!");
            clearStudentFields();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Student not found! Student ID cannot be changed.");
        }
    }

    private void deleteStudent() {
        String id = txtStudentId.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter Student ID.");
            return;
        }

        Student student = studentService.searchStudent(id);

        if (student == null) {
            JOptionPane.showMessageDialog(this,
                    "Student not found!");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this student?",
                "Delete Confirmation",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            studentService.deleteStudent(id);
            refreshStudentTable();
            refreshDashboard();
            JOptionPane.showMessageDialog(this,
                    "Student deleted successfully!");
            clearStudentFields();
        }
    }

    private void showAllStudents() {
        refreshStudentTable();
        clearStudentFields();
    }

    private void clearStudentFields() {
        txtStudentId.setText("");
        txtStudentName.setText("");
        txtDepartment.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        studentTable.clearSelection();
    }

    private boolean validateStudentFields() {
        String id = txtStudentId.getText().trim();
        String name = txtStudentName.getText().trim();
        String department = txtDepartment.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        if (id.isEmpty() || name.isEmpty() || department.isEmpty()
                || email.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields.");
            return false;
        }

        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid email address.");
            return false;
        }

        // Phone must contain only digits (loop checks each character)
        for (int i = 0; i < phone.length(); i++) {
            if (!Character.isDigit(phone.charAt(i))) {
                JOptionPane.showMessageDialog(this,
                        "Phone number must contain digits only.");
                return false;
            }
        }

        if (phone.length() < 10 || phone.length() > 15) {
            JOptionPane.showMessageDialog(this,
                    "Phone number must be between 10 and 15 digits.");
            return false;
        }

        return true;
    }

    private void refreshStudentTable() {
        studentTableModel.setRowCount(0);
        for (Student s : studentService.getAllStudents()) {
            Object[] row = {
                    s.getStudentId(),
                    s.getName(),
                    s.getDepartment(),
                    s.getEmail(),
                    s.getPhone()
            };
            studentTableModel.addRow(row);
        }
    }

    private void loadSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow >= 0) {
            txtStudentId.setText(
                    studentTableModel.getValueAt(selectedRow, 0).toString());
            txtStudentName.setText(
                    studentTableModel.getValueAt(selectedRow, 1).toString());
            txtDepartment.setText(
                    studentTableModel.getValueAt(selectedRow, 2).toString());
            txtEmail.setText(
                    studentTableModel.getValueAt(selectedRow, 3).toString());
            txtPhone.setText(
                    studentTableModel.getValueAt(selectedRow, 4).toString());
        }
    }

    // ---------- Attendance Management tab ----------

    private JPanel createAttendancePanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BLUE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 20));
        formPanel.setBackground(Color.WHITE);
        TitledBorderHelper.apply(formPanel, "Attendance Information");

        txtAttendanceId = new JTextField();
        txtAttendanceId.setEditable(false);
        txtAttStudentId = new JTextField();
        txtAttStudentName = new JTextField();
        txtAttStudentName.setEditable(false);
        txtAttDate = new JTextField(LocalDate.now().toString());

        String[] statusOptions = {"Select Status", "Present", "Absent", "Late"};
        cmbStatus = new JComboBox<>(statusOptions);

        formPanel.add(createFormLabel("Attendance ID (auto):"));
        formPanel.add(txtAttendanceId);
        formPanel.add(createFormLabel("Student ID:"));
        formPanel.add(txtAttStudentId);
        formPanel.add(createFormLabel("Student Name (auto):"));
        formPanel.add(txtAttStudentName);
        formPanel.add(createFormLabel("Date (yyyy-MM-dd):"));
        formPanel.add(txtAttDate);
        formPanel.add(createFormLabel("Status:"));
        formPanel.add(cmbStatus);

        // Keep the form at the top of the left side
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(LIGHT_BLUE);
        leftPanel.setPreferredSize(new Dimension(380, 0));
        leftPanel.add(formPanel, BorderLayout.NORTH);
        panel.add(leftPanel, BorderLayout.WEST);

        // Table
        String[] columns = {
                "Attendance ID", "Student ID", "Student Name", "Date", "Status"
        };
        attendanceTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        attendanceTable = new JTable(attendanceTableModel);
        styleTable(attendanceTable);

        JScrollPane scrollPane = new JScrollPane(attendanceTable);
        TitledBorderHelper.apply(scrollPane, "Attendance Records");
        panel.add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        buttonPanel.setBackground(LIGHT_BLUE);

        JButton btnMark = createButton("Mark Attendance");
        JButton btnUpdate = createButton("Update");
        JButton btnDelete = createButton("Delete");
        JButton btnClear = createButton("Clear");

        buttonPanel.add(btnMark);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Event handling
        btnMark.addActionListener(e -> markAttendance());
        btnUpdate.addActionListener(e -> updateAttendance());
        btnDelete.addActionListener(e -> deleteAttendance());
        btnClear.addActionListener(e -> clearAttendanceFields());

        // Pressing Enter in the Student ID field fills the student name
        txtAttStudentId.addActionListener(e -> fillStudentName());

        // Row click loads data into the form
        attendanceTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedAttendance();
            }
        });

        refreshAttendanceTable();
        return panel;
    }

    // Shows the student name for the typed Student ID
    private void fillStudentName() {
        String id = txtAttStudentId.getText().trim();
        Student student = studentService.searchStudent(id);

        if (student != null) {
            txtAttStudentName.setText(student.getName());
        } else {
            txtAttStudentName.setText("");
            if (!id.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Student does not exist!");
            }
        }
    }

    private void markAttendance() {
        String id = txtAttStudentId.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter Student ID.");
            return;
        }

        // A student must exist before attendance can be recorded
        Student student = studentService.searchStudent(id);
        if (student == null) {
            JOptionPane.showMessageDialog(this,
                    "Student does not exist! Please add the student first.");
            return;
        }

        LocalDate date = getValidDate();
        if (date == null) {
            return;
        }

        if (!isStatusSelected()) {
            return;
        }

        String status = cmbStatus.getSelectedItem().toString();

        boolean marked = attendanceService.markAttendance(
                student.getStudentId(), student.getName(), date, status);

        if (marked) {
            refreshAttendanceTable();
            refreshDashboard();
            JOptionPane.showMessageDialog(this,
                    "Attendance marked successfully!");
            clearAttendanceFields();
        } else {
            JOptionPane.showMessageDialog(this,
                    "This student already has attendance for this date!");
        }
    }

    private void updateAttendance() {
        String idText = txtAttendanceId.getText().trim();

        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please select a record from the table to update.");
            return;
        }

        int attendanceId;
        try {
            attendanceId = Integer.parseInt(idText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid Attendance ID.");
            return;
        }

        Attendance record = attendanceService.searchByAttendanceId(attendanceId);
        if (record == null) {
            JOptionPane.showMessageDialog(this,
                    "Attendance record not found!");
            return;
        }

        // Student ID of an existing record cannot be changed
        String studentId = txtAttStudentId.getText().trim();
        if (!record.getStudentId().equalsIgnoreCase(studentId)) {
            JOptionPane.showMessageDialog(this,
                    "Student ID cannot be changed. Only Date and Status can be updated.");
            return;
        }

        LocalDate date = getValidDate();
        if (date == null) {
            return;
        }

        if (!isStatusSelected()) {
            return;
        }

        String status = cmbStatus.getSelectedItem().toString();

        boolean updated = attendanceService.updateAttendance(
                attendanceId, date, status);

        if (updated) {
            refreshAttendanceTable();
            refreshDashboard();
            JOptionPane.showMessageDialog(this,
                    "Attendance updated successfully!");
            clearAttendanceFields();
        } else {
            JOptionPane.showMessageDialog(this,
                    "This student already has attendance for this date!");
        }
    }

    private void deleteAttendance() {
        String idText = txtAttendanceId.getText().trim();

        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please select a record from the table to delete.");
            return;
        }

        int attendanceId;
        try {
            attendanceId = Integer.parseInt(idText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid Attendance ID.");
            return;
        }

        if (attendanceService.searchByAttendanceId(attendanceId) == null) {
            JOptionPane.showMessageDialog(this,
                    "Attendance record not found!");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this attendance record?",
                "Delete Confirmation",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            attendanceService.deleteAttendance(attendanceId);
            refreshAttendanceTable();
            refreshDashboard();
            JOptionPane.showMessageDialog(this,
                    "Attendance deleted successfully!");
            clearAttendanceFields();
        }
    }

    private void clearAttendanceFields() {
        attendanceTable.clearSelection();
        txtAttendanceId.setText("");
        txtAttStudentId.setText("");
        txtAttStudentName.setText("");
        txtAttDate.setText(LocalDate.now().toString());
        cmbStatus.setSelectedIndex(0);
    }

    // Reads the date text. Shows a message and returns null if invalid
    private LocalDate getValidDate() {
        String dateText = txtAttDate.getText().trim();

        if (dateText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter the attendance date.");
            return null;
        }

        try {
            return LocalDate.parse(dateText);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid date! Please use the format yyyy-MM-dd (example: 2026-12-20).");
            return null;
        }
    }

    // Checks that a real status (not "Select Status") is chosen
    private boolean isStatusSelected() {
        if (cmbStatus.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select an attendance status.");
            return false;
        }
        return true;
    }

    private void refreshAttendanceTable() {
        attendanceTableModel.setRowCount(0);
        for (Attendance a : attendanceService.getAllAttendance()) {
            Object[] row = {
                    a.getAttendanceId(),
                    a.getStudentId(),
                    a.getStudentName(),
                    a.getAttendanceDate(),
                    a.getStatus()
            };
            attendanceTableModel.addRow(row);
        }
    }

    private void loadSelectedAttendance() {
        int selectedRow = attendanceTable.getSelectedRow();
        if (selectedRow >= 0) {
            txtAttendanceId.setText(
                    attendanceTableModel.getValueAt(selectedRow, 0).toString());
            txtAttStudentId.setText(
                    attendanceTableModel.getValueAt(selectedRow, 1).toString());
            txtAttStudentName.setText(
                    attendanceTableModel.getValueAt(selectedRow, 2).toString());
            txtAttDate.setText(
                    attendanceTableModel.getValueAt(selectedRow, 3).toString());
            cmbStatus.setSelectedItem(
                    attendanceTableModel.getValueAt(selectedRow, 4).toString());
        }
    }

    // ---------- Attendance Records tab ----------

    private JPanel createRecordsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BLUE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Search panel (top)
        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 10));
        searchPanel.setBackground(Color.WHITE);
        TitledBorderHelper.apply(searchPanel, "Search Attendance");

        txtSearchStudentId = new JTextField(12);
        txtSearchDate = new JTextField(10);

        JButton btnSearchById = createButton("Search by Student ID");
        btnSearchById.setPreferredSize(new Dimension(190, 38));
        JButton btnSearchByDate = createButton("Search by Date");
        btnSearchByDate.setPreferredSize(new Dimension(160, 38));
        JButton btnShowAll = createButton("Show All");
        btnShowAll.setPreferredSize(new Dimension(120, 38));

        searchPanel.add(createFormLabel("Student ID:"));
        searchPanel.add(txtSearchStudentId);
        searchPanel.add(btnSearchById);
        searchPanel.add(createFormLabel("Date (yyyy-MM-dd):"));
        searchPanel.add(txtSearchDate);
        searchPanel.add(btnSearchByDate);
        searchPanel.add(btnShowAll);
        panel.add(searchPanel, BorderLayout.NORTH);

        // Table (center)
        String[] columns = {
                "Attendance ID", "Student ID", "Student Name", "Date", "Status"
        };
        recordsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        recordsTable = new JTable(recordsTableModel);
        styleTable(recordsTable);

        JScrollPane scrollPane = new JScrollPane(recordsTable);
        TitledBorderHelper.apply(scrollPane, "Attendance Records");
        panel.add(scrollPane, BorderLayout.CENTER);

        // Record count label (bottom)
        lblRecordCount = new JLabel("Records shown: 0");
        lblRecordCount.setFont(new Font("Arial", Font.BOLD, 14));
        lblRecordCount.setForeground(DARK_BLUE);
        panel.add(lblRecordCount, BorderLayout.SOUTH);

        // Event handling
        btnSearchById.addActionListener(e -> searchRecordsByStudentId());
        btnSearchByDate.addActionListener(e -> searchRecordsByDate());
        btnShowAll.addActionListener(e -> showAllRecords());

        refreshRecordsTable();
        return panel;
    }

    private void searchRecordsByStudentId() {
        String id = txtSearchStudentId.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter Student ID.");
            return;
        }

        ArrayList<Attendance> result = attendanceService.searchByStudentId(id);
        fillRecordsTable(result);

        if (result.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No attendance records found for this Student ID.");
        }
    }

    private void searchRecordsByDate() {
        String dateText = txtSearchDate.getText().trim();

        if (dateText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a date.");
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateText);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid date! Please use the format yyyy-MM-dd (example: 2026-12-15).");
            return;
        }

        ArrayList<Attendance> result = attendanceService.searchByDate(date);
        fillRecordsTable(result);

        if (result.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No attendance records found for this date.");
        }
    }

    // Clears the search boxes and shows every record
    private void showAllRecords() {
        txtSearchStudentId.setText("");
        txtSearchDate.setText("");
        refreshRecordsTable();
    }

    // Shows all records in the Records tab table
    private void refreshRecordsTable() {
        fillRecordsTable(attendanceService.getAllAttendance());
    }

    // Puts the given list into the table and updates the count label
    private void fillRecordsTable(ArrayList<Attendance> list) {
        recordsTableModel.setRowCount(0);
        for (Attendance a : list) {
            Object[] row = {
                    a.getAttendanceId(),
                    a.getStudentId(),
                    a.getStudentName(),
                    a.getAttendanceDate(),
                    a.getStatus()
            };
            recordsTableModel.addRow(row);
        }
        lblRecordCount.setText("Records shown: " + list.size());
    }

    // ---------- Helper methods ----------

    // Creates a button with the same style everywhere
    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(BUTTON_BLUE);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(150, 38));
        return button;
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(DARK_BLUE);
        return label;
    }

    // Same table style for every JTable
    private void styleTable(JTable table) {
        table.setRowHeight(26);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(173, 216, 230));
        table.setSelectionForeground(Color.BLACK);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setBackground(DARK_BLUE);
        table.getTableHeader().setForeground(Color.WHITE);
    }

    // Small helper class that gives a dark blue titled border
    private static class TitledBorderHelper {
        static void apply(JComponent component, String title) {
            javax.swing.border.TitledBorder border =
                    BorderFactory.createTitledBorder(
                            BorderFactory.createLineBorder(DARK_BLUE, 1),
                            title);
            border.setTitleFont(new Font("Arial", Font.BOLD, 14));
            border.setTitleColor(DARK_BLUE);
            component.setBorder(border);
        }
    }
}