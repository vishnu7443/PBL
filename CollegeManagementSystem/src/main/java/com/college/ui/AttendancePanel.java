package com.college.ui;

import com.college.model.Attendance;
import com.college.model.Student;
import com.college.model.User;
import com.college.service.AttendanceService;
import com.college.service.StudentService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static com.college.ui.MainDashboardFrame.*;

/**
 * Attendance panel.
 * Admin/Staff: mark attendance (bulk per date), view records.
 * Student: view own attendance and percentage only.
 */
public class AttendancePanel extends JPanel {

    private final User loggedInUser;
    private final AttendanceService attendanceService = new AttendanceService();
    private final StudentService studentService = new StudentService();

    private JTable markTable, viewTable;
    private DefaultTableModel markModel, viewModel;
    private JTextField txtDate, txtViewStudentId;
    private JLabel lblPercent;
    private List<Student> allStudents = new ArrayList<>();

    public AttendancePanel(User user) {
        this.loggedInUser = user;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 0));
        setBackground(BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel header = new JLabel("Attendance");
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(TEXT_WHITE);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        add(header, BorderLayout.NORTH);

        boolean canMark = "ADMIN".equals(loggedInUser.getRole()) || "STAFF".equals(loggedInUser.getRole());

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(CARD_BG);
        tabs.setForeground(TEXT_WHITE);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 12));

        if (canMark) {
            tabs.addTab("Mark Attendance", buildMarkPanel());
        }
        tabs.addTab("View Attendance", buildViewPanel());

        add(tabs, BorderLayout.CENTER);
    }

    // ── Mark Attendance tab ────────────────────────────────────
    private JPanel buildMarkPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(16, 0, 0, 0));

        // Controls
        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        ctrl.setBackground(BG_DARK);

        JLabel lblDate = label("Date (yyyy-MM-dd):");
        txtDate = smallField(LocalDate.now().toString());

        JButton btnLoad = smallBtn("Load Students", ACCENT);
        JButton btnSaveAll = smallBtn("Save All", new Color(0x34, 0xA8, 0x53));

        ctrl.add(lblDate);
        ctrl.add(txtDate);
        ctrl.add(btnLoad);
        ctrl.add(btnSaveAll);
        panel.add(ctrl, BorderLayout.NORTH);

        // Table: Student | Name | Status (combo)
        String[] cols = { "Student ID", "Name", "Status" };
        markModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return c == 2;
            }

            @Override
            public Class<?> getColumnClass(int c) {
                return c == 2 ? JComboBox.class : Object.class;
            }
        };
        markTable = new JTable(markModel);
        markTable.setBackground(CARD_BG);
        markTable.setForeground(TEXT_WHITE);
        markTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        markTable.setRowHeight(32);
        markTable.setGridColor(new Color(0x30, 0x35, 0x58));
        markTable.setSelectionBackground(ACCENT);
        markTable.getTableHeader().setBackground(new Color(0x1A, 0x1D, 0x2E));
        markTable.getTableHeader().setForeground(TEXT_MUTED);
        markTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        // Inline JComboBox editor for Status column
        JComboBox<String> statusEditor = new JComboBox<>(new String[] { "P", "A", "L" });
        markTable.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(statusEditor));

        btnLoad.addActionListener(e -> loadStudentsForMarking());
        btnSaveAll.addActionListener(e -> saveAllAttendance());

        JScrollPane scroll = new JScrollPane(markTable);
        scroll.getViewport().setBackground(CARD_BG);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0x3E, 0x44, 0x66)));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private void loadStudentsForMarking() {
        SwingWorker<List<Student>, Void> w = new SwingWorker<>() {
            @Override
            protected List<Student> doInBackground() throws Exception {
                return studentService.getAllStudents();
            }

            @Override
            protected void done() {
                try {
                    allStudents = get();
                    markModel.setRowCount(0);
                    for (Student s : allStudents)
                        markModel.addRow(new Object[] { s.getStudentId(), s.getName(), "P" });
                } catch (Exception e) {
                    showError("Failed to load students.");
                }
            }
        };
        w.execute();
    }

    private void saveAllAttendance() {
        if (markModel.getRowCount() == 0) {
            showError("No students loaded.");
            return;
        }
        LocalDate date;
        try {
            date = LocalDate.parse(txtDate.getText().trim());
        } catch (Exception e) {
            showError("Invalid date. Use yyyy-MM-dd.");
            return;
        }

        List<Attendance> records = new ArrayList<>();
        for (int r = 0; r < markModel.getRowCount(); r++) {
            int sid = (int) markModel.getValueAt(r, 0);
            String st = (String) markModel.getValueAt(r, 2);
            records.add(new Attendance(sid, date, st.charAt(0), loggedInUser.getUserId()));
        }
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                attendanceService.markBulkAttendance(records, loggedInUser.getUserId());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    showInfo("Attendance saved for " + records.size() + " students.");
                } catch (Exception e) {
                    showError("Failed to save attendance.");
                }
            }
        };
        w.execute();
    }

    // ── View Attendance tab ────────────────────────────────────
    private JPanel buildViewPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(16, 0, 0, 0));

        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        ctrl.setBackground(BG_DARK);

        int defaultId = loggedInUser.getRole().equals("STUDENT") && loggedInUser.getRefId() != null
                ? loggedInUser.getRefId()
                : 0;
        txtViewStudentId = smallField(defaultId > 0 ? String.valueOf(defaultId) : "Student ID");

        JButton btnLoad = smallBtn("Load Records", ACCENT);
        lblPercent = new JLabel("Attendance: —");
        lblPercent.setForeground(new Color(0x34, 0xA8, 0x53));
        lblPercent.setFont(new Font("Segoe UI", Font.BOLD, 13));

        ctrl.add(label("Student ID:"));
        ctrl.add(txtViewStudentId);
        ctrl.add(btnLoad);
        ctrl.add(Box.createHorizontalStrut(20));
        ctrl.add(lblPercent);
        panel.add(ctrl, BorderLayout.NORTH);

        String[] cols = { "#", "Date", "Status", "Full Status" };
        viewModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        viewTable = styledTable(viewModel);

        JScrollPane scroll = new JScrollPane(viewTable);
        scroll.getViewport().setBackground(CARD_BG);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0x3E, 0x44, 0x66)));
        panel.add(scroll, BorderLayout.CENTER);

        btnLoad.addActionListener(e -> loadAttendanceRecords());

        // Auto-load for STUDENT role
        if ("STUDENT".equals(loggedInUser.getRole()) && defaultId > 0) {
            SwingUtilities.invokeLater(this::loadAttendanceRecords);
        }
        return panel;
    }

    private void loadAttendanceRecords() {
        int sid;
        try {
            sid = Integer.parseInt(txtViewStudentId.getText().trim());
        } catch (NumberFormatException e) {
            showError("Enter a valid Student ID.");
            return;
        }

        SwingWorker<List<Attendance>, Void> w = new SwingWorker<>() {
            double pct;

            @Override
            protected List<Attendance> doInBackground() throws Exception {
                pct = attendanceService.getAttendancePercentage(sid);
                return attendanceService.getAttendanceByStudent(sid);
            }

            @Override
            protected void done() {
                try {
                    List<Attendance> list = get();
                    viewModel.setRowCount(0);
                    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
                    for (int i = 0; i < list.size(); i++) {
                        Attendance a = list.get(i);
                        viewModel.addRow(new Object[] { i + 1,
                                a.getAttDate() != null ? a.getAttDate().format(fmt) : "",
                                String.valueOf(a.getStatus()), a.getStatusFull() });
                    }
                    String pctStr = String.format("%.1f%%", pct);
                    lblPercent.setText("Attendance: " + pctStr);
                    lblPercent.setForeground(pct < 75 ? new Color(0xFF, 0x5A, 0x5A) : new Color(0x34, 0xA8, 0x53));
                } catch (Exception e) {
                    showError("Failed to load attendance records.");
                }
            }
        };
        w.execute();
    }

    // ── Helpers ────────────────────────────────────────────────
    private JLabel label(String t) {
        JLabel l = new JLabel(t);
        l.setForeground(TEXT_MUTED);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return l;
    }

    private JTextField smallField(String def) {
        JTextField tf = new JTextField(def, 12);
        tf.setBackground(new Color(0x2E, 0x33, 0x55));
        tf.setForeground(TEXT_WHITE);
        tf.setCaretColor(TEXT_WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0x3E, 0x44, 0x66)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return tf;
    }

    private JButton smallBtn(String t, Color bg) {
        JButton b = new JButton(t);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return b;
    }

    private JTable styledTable(DefaultTableModel m) {
        JTable t = new JTable(m);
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
        return t;
    }

    private void showError(String m) {
        JOptionPane.showMessageDialog(this, m, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String m) {
        JOptionPane.showMessageDialog(this, m, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
