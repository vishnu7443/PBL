package com.college.ui;

import com.college.exception.DatabaseException;
import com.college.exception.ValidationException;
import com.college.model.Department;
import com.college.model.Student;
import com.college.model.User;
import com.college.service.DepartmentService;
import com.college.service.StudentService;
import com.college.util.PDFReportUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

import static com.college.ui.MainDashboardFrame.*;

/**
 * Student management panel with full CRUD, dynamic search, and report
 * generation.
 * Write operations (Add/Edit/Delete) are ADMIN-only. All roles can search/view.
 */
public class StudentPanel extends JPanel {

    private final User loggedInUser;
    private final StudentService studentService = new StudentService();
    private final DepartmentService departmentService = new DepartmentService();

    // ── Form fields ────────────────────────────────────────────
    private JTextField txtName, txtEmail, txtPhone, txtDOB, txtAddress, txtUsername, txtPassword;
    private JComboBox<Department> cboDept;
    private JComboBox<String> cboGender;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnReport;

    // ── Search controls ────────────────────────────────────────
    private JTextField txtSearchName, txtSearchEmail, txtSearchPhone;
    private JComboBox<Object> cboSearchDept;

    // ── Table ──────────────────────────────────────────────────
    private JTable table;
    private DefaultTableModel tableModel;
    private Student selectedStudent;
    private List<Student> currentList = new ArrayList<>();

    public StudentPanel(User user) {
        this.loggedInUser = user;
        initUI();
        loadStudents(null);
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 0));
        setBackground(BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // ── Top header ─────────────────────────────────────────
        JLabel header = new JLabel("Student Management");
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(TEXT_WHITE);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        add(header, BorderLayout.NORTH);

        // ── Split: left=form, right=table+search ───────────────
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildFormPanel(), buildTablePanel());
        split.setDividerLocation(340);
        split.setBackground(BG_DARK);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    // ── FORM PANEL ─────────────────────────────────────────────
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 16));

        boolean isAdmin = "ADMIN".equals(loggedInUser.getRole());

        List<Department> depts = new ArrayList<>();
        try {
            depts = departmentService.getAllDepartments();
        } catch (DatabaseException e) {
            showError("Could not load departments: " + e.getMessage());
        }

        cboDept = new JComboBox<>(depts.toArray(new Department[0]));
        cboGender = new JComboBox<>(new String[] { "Male", "Female", "Other" });

        txtName = formField();
        txtEmail = formField();
        txtPhone = formField();
        txtDOB = formField();
        txtDOB.setToolTipText("Format: yyyy-MM-dd");
        txtAddress = formField();
        txtUsername = formField();
        txtPassword = formField();

        styleCombo(cboDept);
        styleCombo(cboGender);

        addFormRow(panel, "Full Name *", txtName);
        addFormRow(panel, "Email *", txtEmail);
        addFormRow(panel, "Phone *", txtPhone);
        addFormRow(panel, "DOB (yyyy-MM-dd) *", txtDOB);
        addFormRow(panel, "Gender", cboGender);
        addFormRow(panel, "Department *", cboDept);
        addFormRow(panel, "Address", txtAddress);
        addFormRow(panel, "── Login Account ──", null);
        addFormRow(panel, "Username *", txtUsername);
        addFormRow(panel, "Password *", txtPassword);

        panel.add(Box.createVerticalStrut(16));

        // ── Buttons ───────────────────────────────────────────
        btnAdd = actionButton("Add Student", ACCENT);
        btnUpdate = actionButton("Update", new Color(0x34, 0xA8, 0x53));
        btnDelete = actionButton("Delete", new Color(0xE5, 0x39, 0x35));
        btnClear = actionButton("Clear", new Color(0x60, 0x60, 0x80));
        btnReport = actionButton("PDF Report", new Color(0x9C, 0x27, 0xB0));

        btnAdd.addActionListener(e -> addStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnClear.addActionListener(e -> clearForm());
        btnReport.addActionListener(e -> generateReport());

        // Role-gate: only ADMIN can mutate
        btnAdd.setEnabled(isAdmin);
        btnUpdate.setEnabled(isAdmin);
        btnDelete.setEnabled(isAdmin);

        JPanel btnRow1 = row(btnAdd, btnClear);
        JPanel btnRow2 = row(btnUpdate, btnDelete);
        JPanel btnRow3 = row(btnReport);

        panel.add(btnRow1);
        panel.add(Box.createVerticalStrut(6));
        panel.add(btnRow2);
        panel.add(Box.createVerticalStrut(6));
        panel.add(btnRow3);

        return panel;
    }

    // ── TABLE PANEL (search + table) ───────────────────────────
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(0, 10, 0, 0));

        // Search bar
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setBackground(BG_DARK);
        txtSearchName = searchField("Name filter");
        txtSearchEmail = searchField("Email filter");
        txtSearchPhone = searchField("Phone filter");

        List<Department> allDepts = new ArrayList<>();
        try {
            allDepts = departmentService.getAllDepartments();
        } catch (DatabaseException ignored) {
        }
        Object[] deptItems = new Object[allDepts.size() + 1];
        deptItems[0] = "All Departments";
        for (int i = 0; i < allDepts.size(); i++)
            deptItems[i + 1] = allDepts.get(i);
        cboSearchDept = new JComboBox<>(deptItems);
        styleCombo(cboSearchDept);
        cboSearchDept.setPreferredSize(new Dimension(160, 32));

        JButton btnSearch = new JButton("🔍 Search");
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSearch.setBackground(ACCENT);
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFocusPainted(false);
        btnSearch.setBorderPainted(false);
        btnSearch.addActionListener(e -> doSearch());

        JButton btnRefresh = new JButton("↺");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnRefresh.setBackground(new Color(0x60, 0x60, 0x80));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBorderPainted(false);
        btnRefresh.addActionListener(e -> {
            txtSearchName.setText("");
            txtSearchEmail.setText("");
            txtSearchPhone.setText("");
            cboSearchDept.setSelectedIndex(0);
            loadStudents(null);
        });

        searchPanel.add(txtSearchName);
        searchPanel.add(txtSearchEmail);
        searchPanel.add(txtSearchPhone);
        searchPanel.add(cboSearchDept);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);
        panel.add(searchPanel, BorderLayout.NORTH);

        // Table
        String[] cols = { "ID", "Name", "Email", "Phone", "Department", "Gender", "Enrolled" };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = styledTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                populateFormFromSelection();
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(CARD_BG);
        scroll.getViewport().setBackground(CARD_BG);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0x3E, 0x44, 0x66)));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // ── Data operations ────────────────────────────────────────
    private void addStudent() {
        try {
            Student s = buildStudentFromForm();
            String uname = txtUsername.getText().trim();
            String pass = txtPassword.getText().trim();
            studentService.addStudent(s, uname, pass);
            showInfo("Student added successfully.");
            clearForm();
            loadStudents(null);
        } catch (ValidationException | DatabaseException ex) {
            showError(ex.getMessage());
        }
    }

    private void updateStudent() {
        if (selectedStudent == null) {
            showError("Select a student from the table first.");
            return;
        }
        try {
            Student s = buildStudentFromForm();
            s.setStudentId(selectedStudent.getStudentId());
            studentService.updateStudent(s);
            showInfo("Student updated.");
            clearForm();
            loadStudents(null);
        } catch (ValidationException | DatabaseException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteStudent() {
        if (selectedStudent == null) {
            showError("Select a student to delete.");
            return;
        }
        int res = JOptionPane.showConfirmDialog(this,
                "Delete student: " + selectedStudent.getName() + "?\nThis will delete all related records.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (res != JOptionPane.YES_OPTION)
            return;
        try {
            studentService.deleteStudent(selectedStudent.getStudentId());
            showInfo("Student deleted.");
            clearForm();
            loadStudents(null);
        } catch (DatabaseException ex) {
            showError(ex.getMessage());
        }
    }

    private void generateReport() {
        if (selectedStudent == null) {
            showError("Select a student to generate report.");
            return;
        }
        try {
            List<com.college.model.Marks> marks = new com.college.service.MarksService()
                    .getMarksByStudent(selectedStudent.getStudentId());
            List<com.college.model.Attendance> att = new com.college.service.AttendanceService()
                    .getAttendanceByStudent(selectedStudent.getStudentId());
            List<com.college.model.Fee> fees = new com.college.service.FeeService()
                    .getFeesByStudent(selectedStudent.getStudentId());
            String path = PDFReportUtil.generateStudentReport(selectedStudent, marks, att, fees);
            if (path != null) {
                showInfo("Report saved to: " + path);
                PDFReportUtil.openPDF(path);
            } else
                showError("Report generation failed.");
        } catch (DatabaseException ex) {
            showError(ex.getMessage());
        }
    }

    private void doSearch() {
        Map<String, Object> filters = new HashMap<>();
        String name = txtSearchName.getText().trim();
        String email = txtSearchEmail.getText().trim();
        String phone = txtSearchPhone.getText().trim();
        if (!name.isEmpty())
            filters.put("name", name);
        if (!email.isEmpty())
            filters.put("email", email);
        if (!phone.isEmpty())
            filters.put("phone", phone);
        Object sel = cboSearchDept.getSelectedItem();
        if (sel instanceof Department)
            filters.put("deptId", ((Department) sel).getDeptId());
        loadStudents(filters.isEmpty() ? null : filters);
    }

    private void loadStudents(Map<String, Object> filters) {
        SwingWorker<List<Student>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Student> doInBackground() throws Exception {
                return filters == null
                        ? studentService.getAllStudents()
                        : studentService.searchStudents(filters);
            }

            @Override
            protected void done() {
                try {
                    currentList = get();
                    refreshTable(currentList);
                } catch (Exception e) {
                    showError("Failed to load students.");
                }
            }
        };
        worker.execute();
    }

    private void refreshTable(List<Student> students) {
        tableModel.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        for (Student s : students) {
            tableModel.addRow(new Object[] {
                    s.getStudentId(), s.getName(), s.getEmail(), s.getPhone(),
                    s.getDeptName(), s.getGender(),
                    s.getEnrollmentDate() != null ? s.getEnrollmentDate().format(fmt) : ""
            });
        }
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0)
            return;
        int idx = table.convertRowIndexToModel(row);
        selectedStudent = currentList.get(idx);
        txtName.setText(selectedStudent.getName());
        txtEmail.setText(selectedStudent.getEmail());
        txtPhone.setText(selectedStudent.getPhone());
        txtDOB.setText(selectedStudent.getDob() != null ? selectedStudent.getDob().toString() : "");
        txtAddress.setText(selectedStudent.getAddress() != null ? selectedStudent.getAddress() : "");
        cboGender.setSelectedItem(selectedStudent.getGender());
        for (int i = 0; i < cboDept.getItemCount(); i++) {
            if (cboDept.getItemAt(i).getDeptId() == selectedStudent.getDeptId()) {
                cboDept.setSelectedIndex(i);
                break;
            }
        }
        txtUsername.setText("");
        txtPassword.setText("");
    }

    private Student buildStudentFromForm() throws ValidationException {
        Student s = new Student();
        s.setName(txtName.getText().trim());
        s.setEmail(txtEmail.getText().trim());
        s.setPhone(txtPhone.getText().trim());
        try {
            s.setDob(LocalDate.parse(txtDOB.getText().trim()));
        } catch (Exception e) {
            throw new ValidationException("DOB", "Date of Birth must be in format yyyy-MM-dd.");
        }
        s.setGender((String) cboGender.getSelectedItem());
        Department dept = (Department) cboDept.getSelectedItem();
        if (dept != null)
            s.setDeptId(dept.getDeptId());
        s.setAddress(txtAddress.getText().trim());
        return s;
    }

    private void clearForm() {
        txtName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        txtDOB.setText("");
        txtAddress.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        cboGender.setSelectedIndex(0);
        if (cboDept.getItemCount() > 0)
            cboDept.setSelectedIndex(0);
        selectedStudent = null;
        table.clearSelection();
    }

    // ── UI helpers ─────────────────────────────────────────────
    private void addFormRow(JPanel panel, String label, JComponent comp) {
        if (label.startsWith("──")) {
            JLabel sep = new JLabel(label);
            sep.setFont(new Font("Segoe UI", Font.BOLD, 10));
            sep.setForeground(TEXT_MUTED);
            sep.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(Box.createVerticalStrut(10));
            panel.add(sep);
            panel.add(Box.createVerticalStrut(4));
            return;
        }
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(3));
        if (comp != null) {
            comp.setAlignmentX(Component.LEFT_ALIGNMENT);
            comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            panel.add(comp);
            panel.add(Box.createVerticalStrut(8));
        }
    }

    private JTextField formField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBackground(new Color(0x2E, 0x33, 0x55));
        tf.setForeground(TEXT_WHITE);
        tf.setCaretColor(TEXT_WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x3E, 0x44, 0x66), 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return tf;
    }

    private JTextField searchField(String hint) {
        JTextField tf = new JTextField(10);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tf.setBackground(new Color(0x2E, 0x33, 0x55));
        tf.setForeground(TEXT_WHITE);
        tf.setCaretColor(TEXT_WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x3E, 0x44, 0x66), 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        tf.setPreferredSize(new Dimension(130, 32));
        return tf;
    }

    private void styleCombo(JComboBox<?> cb) {
        cb.setBackground(new Color(0x2E, 0x33, 0x55));
        cb.setForeground(TEXT_WHITE);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    }

    private JButton actionButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel row(JButton... buttons) {
        JPanel p = new JPanel(new GridLayout(1, buttons.length, 6, 0));
        p.setBackground(CARD_BG);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (JButton b : buttons)
            p.add(b);
        return p;
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setBackground(CARD_BG);
        t.setForeground(TEXT_WHITE);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setRowHeight(30);
        t.setGridColor(new Color(0x30, 0x35, 0x58));
        t.setSelectionBackground(ACCENT);
        t.setSelectionForeground(Color.WHITE);
        t.setFocusable(false);
        t.getTableHeader().setBackground(new Color(0x1A, 0x1D, 0x2E));
        t.getTableHeader().setForeground(TEXT_MUTED);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.setAutoCreateRowSorter(true);
        return t;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
