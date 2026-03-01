package com.college.ui;

import com.college.exception.DatabaseException;
import com.college.exception.ValidationException;
import com.college.model.Fee;
import com.college.model.Student;
import com.college.model.User;
import com.college.service.FeeService;
import com.college.service.StudentService;
import com.college.util.PDFReportUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static com.college.ui.MainDashboardFrame.*;

/**
 * Fee panel.
 * Admin: add fee records, process payments, view all/pending.
 * Student: view own fee records, generate receipt.
 */
public class FeePanel extends JPanel {

    private final User loggedInUser;
    private final FeeService feeService = new FeeService();
    private final StudentService studentService = new StudentService();

    private JTextField txtStudentId, txtTotalAmount, txtPaidAmount, txtAcadYear, txtPayAmount;
    private JLabel lblPending;
    private JButton btnAddRecord, btnPayFee, btnLoadFees, btnReceipt, btnAllPending;

    private JTable table;
    private DefaultTableModel tableModel;
    private Fee selectedFee;
    private List<Fee> currentList = new ArrayList<>();

    public FeePanel(User user) {
        this.loggedInUser = user;
        initUI();
        if ("STUDENT".equals(loggedInUser.getRole()) && loggedInUser.getRefId() != null) {
            txtStudentId.setText(String.valueOf(loggedInUser.getRefId()));
            loadFeesForStudent();
        }
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 0));
        setBackground(BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel header = new JLabel("Fee Management");
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(TEXT_WHITE);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        add(header, BorderLayout.NORTH);

        boolean isAdmin = "ADMIN".equals(loggedInUser.getRole());

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildForm(isAdmin), buildTablePanel());
        split.setDividerLocation(310);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    private JPanel buildForm(boolean isAdmin) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(CARD_BG);
        p.setBorder(new EmptyBorder(20, 20, 20, 16));

        txtStudentId = formField();
        txtTotalAmount = formField();
        txtPaidAmount = formField();
        txtPaidAmount.setText("0");
        txtAcadYear = formField();
        txtAcadYear.setText("2024-25");
        txtPayAmount = formField();
        lblPending = new JLabel("—");
        lblPending.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblPending.setForeground(new Color(0xFF, 0xA0, 0x00));

        addRow(p, "Student ID *", txtStudentId);
        addRow(p, "── Add Fee Record ──", null);
        addRow(p, "Total Amount *", txtTotalAmount);
        addRow(p, "Initial Paid", txtPaidAmount);
        addRow(p, "Academic Year *", txtAcadYear);
        addRow(p, "── Payment ──", null);
        addRow(p, "Pay Amount", txtPayAmount);
        addRow(p, "Pending (₹)", lblPending);

        p.add(Box.createVerticalStrut(14));

        btnLoadFees = actionBtn("Load Fees", new Color(0x60, 0x60, 0x80));
        btnAddRecord = actionBtn("Add Fee Record", ACCENT);
        btnPayFee = actionBtn("Process Payment", new Color(0x34, 0xA8, 0x53));
        btnReceipt = actionBtn("Generate Receipt", new Color(0x9C, 0x27, 0xB0));
        btnAllPending = actionBtn("View All Pending", new Color(0xFF, 0x6F, 0x00));

        btnAddRecord.setEnabled(isAdmin);
        btnAllPending.setEnabled(isAdmin);

        btnLoadFees.addActionListener(e -> loadFeesForStudent());
        btnAddRecord.addActionListener(e -> addFeeRecord());
        btnPayFee.addActionListener(e -> processFeePayment());
        btnReceipt.addActionListener(e -> generateReceipt());
        btnAllPending.addActionListener(e -> loadAllPendingFees());

        p.add(rowOf(btnLoadFees));
        p.add(Box.createVerticalStrut(6));
        p.add(rowOf(btnAddRecord));
        p.add(Box.createVerticalStrut(6));
        p.add(rowOf(btnPayFee, btnReceipt));
        p.add(Box.createVerticalStrut(6));
        p.add(rowOf(btnAllPending));
        return p;
    }

    private JPanel buildTablePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 0));
        p.setBackground(BG_DARK);
        p.setBorder(new EmptyBorder(0, 10, 0, 0));

        String[] cols = { "Fee ID", "Student", "Academic Year", "Total (₹)", "Paid (₹)", "Pending (₹)", "Receipt" };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = styledTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                onSelectionChange();
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(CARD_BG);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0x3E, 0x44, 0x66)));
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private void addFeeRecord() {
        try {
            String idStr = txtStudentId.getText().trim();
            if (idStr.isEmpty())
                throw new ValidationException("Student ID", "Enter a Student ID.");
            Fee fee = new Fee();
            fee.setStudentId(Integer.parseInt(idStr));
            double total = Double.parseDouble(txtTotalAmount.getText().trim());
            double paid = Double.parseDouble(txtPaidAmount.getText().trim());
            fee.setTotalAmount(total);
            fee.setPaidAmount(paid);
            fee.setAcademicYear(txtAcadYear.getText().trim());
            Fee created = feeService.createFeeRecord(fee);
            showInfo("Fee record created. Pending: ₹" + String.format("%.2f", created.getPendingAmount()));
            loadFeesForStudent();
        } catch (ValidationException | DatabaseException ex) {
            showError(ex.getMessage());
        } catch (NumberFormatException ex) {
            showError("Amount fields must be numeric.");
        }
    }

    private void processFeePayment() {
        if (selectedFee == null) {
            showError("Select a fee record from the table first.");
            return;
        }
        String amtStr = txtPayAmount.getText().trim();
        if (amtStr.isEmpty()) {
            showError("Enter payment amount.");
            return;
        }
        try {
            double amount = Double.parseDouble(amtStr);
            Fee updated = feeService.payFee(selectedFee.getFeeId(), amount);
            showInfo("Payment of ₹" + String.format("%.2f", amount) + " processed.\nRemaining: ₹" +
                    String.format("%.2f", updated.getPendingAmount()));
            txtPayAmount.setText("");
            loadFeesForStudent();
        } catch (ValidationException | DatabaseException ex) {
            showError(ex.getMessage());
        } catch (NumberFormatException e) {
            showError("Payment amount must be numeric.");
        }
    }

    private void generateReceipt() {
        if (selectedFee == null) {
            showError("Select a fee record first.");
            return;
        }
        try {
            String sidStr = txtStudentId.getText().trim();
            if (sidStr.isEmpty()) {
                showError("Enter Student ID first.");
                return;
            }
            Student student = studentService.getStudentById(Integer.parseInt(sidStr));
            if (student == null) {
                showError("Student not found.");
                return;
            }
            String path = PDFReportUtil.generateFeeReceipt(selectedFee, student);
            if (path != null) {
                showInfo("Receipt saved: " + path);
                PDFReportUtil.openPDF(path);
            } else
                showError("Receipt generation failed.");
        } catch (DatabaseException ex) {
            showError(ex.getMessage());
        } catch (NumberFormatException e) {
            showError("Invalid Student ID.");
        }
    }

    private void loadFeesForStudent() {
        String idStr = txtStudentId.getText().trim();
        if (idStr.isEmpty()) {
            showError("Enter Student ID.");
            return;
        }
        int sid;
        try {
            sid = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            showError("Invalid Student ID.");
            return;
        }
        SwingWorker<List<Fee>, Void> w = new SwingWorker<>() {
            @Override
            protected List<Fee> doInBackground() throws Exception {
                return feeService.getFeesByStudent(sid);
            }

            @Override
            protected void done() {
                try {
                    currentList = get();
                    refreshTable();
                } catch (Exception e) {
                    showError("Failed to load fees.");
                }
            }
        };
        w.execute();
    }

    private void loadAllPendingFees() {
        SwingWorker<List<Fee>, Void> w = new SwingWorker<>() {
            @Override
            protected List<Fee> doInBackground() throws Exception {
                return feeService.getAllPendingFees();
            }

            @Override
            protected void done() {
                try {
                    currentList = get();
                    refreshTable();
                } catch (Exception e) {
                    showError("Failed to load pending fees.");
                }
            }
        };
        w.execute();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Fee f : currentList) {
            String name = f.getStudentName() != null ? f.getStudentName() : String.valueOf(f.getStudentId());
            tableModel.addRow(new Object[] { f.getFeeId(), name, f.getAcademicYear(),
                    String.format("%.2f", f.getTotalAmount()),
                    String.format("%.2f", f.getPaidAmount()),
                    String.format("%.2f", f.getPendingAmount()),
                    f.getReceiptNo() != null ? f.getReceiptNo() : "—" });
        }
    }

    private void onSelectionChange() {
        int row = table.getSelectedRow();
        if (row < 0)
            return;
        selectedFee = currentList.get(table.convertRowIndexToModel(row));
        lblPending.setText("₹" + String.format("%.2f", selectedFee.getPendingAmount()));
    }

    // ── UI helpers ─────────────────────────────────────────────
    private void addRow(JPanel p, String lbl, JComponent comp) {
        if (lbl.startsWith("──")) {
            JLabel sep = new JLabel(lbl);
            sep.setFont(new Font("Segoe UI", Font.BOLD, 10));
            sep.setForeground(TEXT_MUTED);
            sep.setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(Box.createVerticalStrut(8));
            p.add(sep);
            p.add(Box.createVerticalStrut(4));
            return;
        }
        JLabel label = new JLabel(lbl);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label.setForeground(TEXT_MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(label);
        p.add(Box.createVerticalStrut(3));
        comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        p.add(comp);
        p.add(Box.createVerticalStrut(8));
    }

    private JTextField formField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBackground(new Color(0x2E, 0x33, 0x55));
        tf.setForeground(TEXT_WHITE);
        tf.setCaretColor(TEXT_WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0x3E, 0x44, 0x66), 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return tf;
    }

    private JButton actionBtn(String t, Color bg) {
        JButton b = new JButton(t);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        return b;
    }

    private JPanel rowOf(JButton... btns) {
        JPanel p = new JPanel(new GridLayout(1, btns.length, 6, 0));
        p.setBackground(CARD_BG);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (JButton b : btns)
            p.add(b);
        return p;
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
