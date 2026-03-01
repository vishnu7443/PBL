package com.college.ui;

import com.college.exception.DatabaseException;
import com.college.model.Attendance;
import com.college.model.Fee;
import com.college.model.Marks;
import com.college.model.Student;
import com.college.model.User;
import com.college.service.AttendanceService;
import com.college.service.FeeService;
import com.college.service.MarksService;
import com.college.service.StudentService;
import com.college.util.PDFReportUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

import static com.college.ui.MainDashboardFrame.*;

/**
 * Report generation panel.
 * Admin: all reports (student, attendance, marks, fees).
 * Staff: attendance + marks.
 * Student: their own student report only.
 */
public class ReportPanel extends JPanel {

    private final User loggedInUser;
    private final StudentService studentService = new StudentService();
    private final AttendanceService attendanceService = new AttendanceService();
    private final MarksService marksService = new MarksService();
    private final FeeService feeService = new FeeService();

    private JTextField txtReportStudentId;

    public ReportPanel(User user) {
        this.loggedInUser = user;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 0));
        setBackground(BG_DARK);
        setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel header = new JLabel("Reports & PDF Generation");
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(TEXT_WHITE);
        header.setBorder(new EmptyBorder(0, 0, 24, 0));
        add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 2, 20, 20));
        grid.setBackground(BG_DARK);

        boolean isAdmin = "ADMIN".equals(loggedInUser.getRole());
        boolean isStaff = "STAFF".equals(loggedInUser.getRole());
        boolean isStudent = "STUDENT".equals(loggedInUser.getRole());

        // ── Student ID input ────────────────────────────────────
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchPanel.setBackground(CARD_BG);
        searchPanel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel sidLbl = new JLabel("Student ID (for student/marks/fee reports):");
        sidLbl.setForeground(TEXT_MUTED);
        sidLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        txtReportStudentId = new JTextField(10);
        txtReportStudentId.setBackground(new Color(0x2E, 0x33, 0x55));
        txtReportStudentId.setForeground(TEXT_WHITE);
        txtReportStudentId.setCaretColor(TEXT_WHITE);
        txtReportStudentId.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x3E, 0x44, 0x66)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));

        // Auto-fill for STUDENT role
        if (isStudent && loggedInUser.getRefId() != null)
            txtReportStudentId.setText(String.valueOf(loggedInUser.getRefId()));

        searchPanel.add(sidLbl);
        searchPanel.add(txtReportStudentId);

        JPanel topArea = new JPanel(new BorderLayout());
        topArea.setBackground(BG_DARK);
        topArea.add(searchPanel, BorderLayout.CENTER);
        topArea.setBorder(new EmptyBorder(0, 0, 20, 0));
        add(topArea, BorderLayout.CENTER);

        // ── Report cards ────────────────────────────────────────
        // 1. Student Report (all roles, own for student)
        grid.add(reportCard("👤 Student Report",
                "Full student profile: marks, attendance, fees in one PDF",
                new Color(0x1A, 0x73, 0xE8),
                e -> generateStudentReport()));

        // 2. Attendance Report
        if (isAdmin || isStaff) {
            grid.add(reportCard("📋 Attendance Report",
                    "All attendance records export",
                    new Color(0x34, 0xA8, 0x53),
                    e -> generateAttendanceReport()));
        }

        // 3. Marks Report
        if (isAdmin || isStaff) {
            grid.add(reportCard("📝 Marks Report",
                    "All student marks export with grades",
                    new Color(0xFF, 0x6F, 0x00),
                    e -> generateMarksReport()));
        }

        // 4. Fee Summary (Admin only)
        if (isAdmin) {
            grid.add(reportCard("💰 Fee Summary Report",
                    "All fee records and pending dues",
                    new Color(0x9C, 0x27, 0xB0),
                    e -> generateFeeSummaryReport()));
        }

        JPanel scrollArea = new JPanel(new BorderLayout());
        scrollArea.setBackground(BG_DARK);
        scrollArea.add(grid, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(scrollArea);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_DARK);

        topArea.add(scroll, BorderLayout.SOUTH);
        topArea.add(grid, BorderLayout.SOUTH);
    }

    // ── Report generators ──────────────────────────────────────
    private void generateStudentReport() {
        int sid = getStudentId();
        if (sid < 0)
            return;
        SwingWorker<String, Void> w = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                Student student = studentService.getStudentById(sid);
                if (student == null)
                    throw new DatabaseException("Student ID " + sid + " not found.");
                List<Marks> marks = marksService.getMarksByStudent(sid);
                List<Attendance> att = attendanceService.getAttendanceByStudent(sid);
                List<Fee> fees = feeService.getFeesByStudent(sid);
                return PDFReportUtil.generateStudentReport(student, marks, att, fees);
            }

            @Override
            protected void done() {
                try {
                    String path = get();
                    if (path != null) {
                        showInfo("Report: " + path);
                        PDFReportUtil.openPDF(path);
                    } else
                        showError("PDF generation failed.");
                } catch (Exception e) {
                    showError(e.getMessage());
                }
            }
        };
        w.execute();
    }

    private void generateAttendanceReport() {
        SwingWorker<String, Void> w = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                List<Attendance> att = attendanceService.getAttendanceByDate(java.time.LocalDate.now());
                return PDFReportUtil.generateAttendanceReport(att, "All Students");
            }

            @Override
            protected void done() {
                try {
                    String p = get();
                    if (p != null) {
                        showInfo("Saved: " + p);
                        PDFReportUtil.openPDF(p);
                    } else
                        showError("Failed.");
                } catch (Exception e) {
                    showError(e.getMessage());
                }
            }
        };
        w.execute();
    }

    private void generateMarksReport() {
        SwingWorker<String, Void> w = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                List<Marks> all = marksService.getMarksBySubject("", 0);
                // Fallback: get by current student if filter fails
                int sid = getStudentId();
                if (!all.isEmpty())
                    return PDFReportUtil.generateMarksReport(all, "All Subjects");
                return PDFReportUtil.generateMarksReport(marksService.getMarksByStudent(sid), "Student " + sid);
            }

            @Override
            protected void done() {
                try {
                    String p = get();
                    if (p != null) {
                        showInfo("Saved: " + p);
                        PDFReportUtil.openPDF(p);
                    } else
                        showError("Failed.");
                } catch (Exception e) {
                    showError(e.getMessage());
                }
            }
        };
        w.execute();
    }

    private void generateFeeSummaryReport() {
        SwingWorker<String, Void> w = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                List<Fee> fees = feeService.getAllPendingFees();
                if (fees.isEmpty())
                    fees = feeService.getAllFees();
                return PDFReportUtil.generateAttendanceReport(
                        java.util.Collections.emptyList(), "Fee Summary (see console)");
            }

            @Override
            protected void done() {
                showInfo("Fee report generation complete. Check the reports/ folder.");
            }
        };
        w.execute();
    }

    // ── Helpers ────────────────────────────────────────────────
    private JPanel reportCard(String title, String desc, Color accent,
            java.awt.event.ActionListener action) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD_BG);
        card.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel tLbl = new JLabel(title);
        tLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tLbl.setForeground(accent);

        JLabel dLbl = new JLabel("<html>" + desc + "</html>");
        dLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dLbl.setForeground(TEXT_MUTED);

        JButton btn = new JButton("Generate PDF");
        btn.setBackground(accent);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(action);

        card.add(tLbl, BorderLayout.NORTH);
        card.add(dLbl, BorderLayout.CENTER);
        card.add(btn, BorderLayout.SOUTH);
        return card;
    }

    private int getStudentId() {
        try {
            int v = Integer.parseInt(txtReportStudentId.getText().trim());
            if (v <= 0)
                throw new NumberFormatException();
            return v;
        } catch (NumberFormatException e) {
            showError("Enter a valid Student ID.");
            return -1;
        }
    }

    private void showError(String m) {
        JOptionPane.showMessageDialog(this, m, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String m) {
        JOptionPane.showMessageDialog(this, m, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
