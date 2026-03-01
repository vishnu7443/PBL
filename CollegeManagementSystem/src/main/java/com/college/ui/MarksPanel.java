package com.college.ui;

import com.college.exception.DatabaseException;
import com.college.exception.ValidationException;
import com.college.model.Marks;
import com.college.model.User;
import com.college.service.MarksService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static com.college.ui.MainDashboardFrame.*;

/**
 * Marks panel.
 * Admin/Staff: add/update/delete marks.
 * Student: view own marks.
 * Oracle trigger auto-fills TOTAL and GRADE.
 */
public class MarksPanel extends JPanel {

    private final User loggedInUser;
    private final MarksService marksService = new MarksService();

    private JTextField txtStudentId, txtSubject, txtSemester, txtInternal, txtExternal;
    private JLabel lblTotal, lblGrade;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnLoad;
    private JTable table;
    private DefaultTableModel tableModel;
    private Marks selectedMark;
    private List<Marks> currentList = new ArrayList<>();

    public MarksPanel(User user) {
        this.loggedInUser = user;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 0));
        setBackground(BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel header = new JLabel("Marks Management");
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(TEXT_WHITE);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        add(header, BorderLayout.NORTH);

        boolean canEdit = "ADMIN".equals(loggedInUser.getRole()) || "STAFF".equals(loggedInUser.getRole());

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildForm(canEdit), buildTablePanel());
        split.setDividerLocation(300);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        // Auto-load for student
        if ("STUDENT".equals(loggedInUser.getRole()) && loggedInUser.getRefId() != null) {
            txtStudentId.setText(String.valueOf(loggedInUser.getRefId()));
            loadMarks();
        }
    }

    private JPanel buildForm(boolean canEdit) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(CARD_BG);
        p.setBorder(new EmptyBorder(20, 20, 20, 16));

        txtStudentId = formField();
        txtSubject = formField();
        txtSemester = formField();
        txtInternal = formField();
        txtExternal = formField();
        lblTotal = resultLabel("—");
        lblGrade = resultLabel("—");

        addRow(p, "Student ID *", txtStudentId);
        addRow(p, "Subject *", txtSubject);
        addRow(p, "Semester", txtSemester);
        addRow(p, "Internal (0-50) *", txtInternal);
        addRow(p, "External (0-50) *", txtExternal);
        addRow(p, "Total (auto)", lblTotal);
        addRow(p, "Grade (auto)", lblGrade);

        p.add(Box.createVerticalStrut(16));

        btnLoad = actionBtn("Load Student Marks", new Color(0x60, 0x60, 0x80));
        btnAdd = actionBtn("Add Marks", ACCENT);
        btnUpdate = actionBtn("Update", new Color(0x34, 0xA8, 0x53));
        btnDelete = actionBtn("Delete", new Color(0xE5, 0x39, 0x35));
        btnClear = actionBtn("Clear", new Color(0x50, 0x55, 0x80));

        btnLoad.addActionListener(e -> loadMarks());
        btnAdd.addActionListener(e -> addMarks());
        btnUpdate.addActionListener(e -> updateMarks());
        btnDelete.addActionListener(e -> deleteMarks());
        btnClear.addActionListener(e -> clearForm());

        btnAdd.setEnabled(canEdit);
        btnUpdate.setEnabled(canEdit);
        btnDelete.setEnabled(canEdit);

        JPanel row1 = rowOf(btnLoad, btnClear);
        JPanel row2 = rowOf(btnAdd);
        JPanel row3 = rowOf(btnUpdate, btnDelete);

        p.add(row1);
        p.add(Box.createVerticalStrut(6));
        p.add(row2);
        p.add(Box.createVerticalStrut(6));
        p.add(row3);
        return p;
    }

    private JPanel buildTablePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(BG_DARK);
        p.setBorder(new EmptyBorder(0, 10, 0, 0));

        String[] cols = { "ID", "Subject", "Sem", "Internal", "External", "Total", "Grade" };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = styledTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                populateForm();
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(CARD_BG);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0x3E, 0x44, 0x66)));
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private void addMarks() {
        try {
            Marks m = buildFromForm();
            Marks saved = marksService.addMarks(m);
            if (saved != null) {
                lblTotal.setText(String.valueOf(saved.getTotal()));
                lblGrade.setText(saved.getGrade());
                showInfo("Marks saved. Total: " + saved.getTotal() + ", Grade: " + saved.getGrade());
            }
            loadMarks();
        } catch (ValidationException | DatabaseException ex) {
            showError(ex.getMessage());
        }
    }

    private void updateMarks() {
        if (selectedMark == null) {
            showError("Select a marks row first.");
            return;
        }
        try {
            Marks m = buildFromForm();
            m.setMarkId(selectedMark.getMarkId());
            Marks updated = marksService.updateMarks(m);
            if (updated != null) {
                lblTotal.setText(String.valueOf(updated.getTotal()));
                lblGrade.setText(updated.getGrade());
                showInfo("Marks updated. Total: " + updated.getTotal() + ", Grade: " + updated.getGrade());
            }
            loadMarks();
        } catch (ValidationException | DatabaseException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteMarks() {
        if (selectedMark == null) {
            showError("Select a marks row to delete.");
            return;
        }
        int res = JOptionPane.showConfirmDialog(this, "Delete marks for subject: " + selectedMark.getSubject() + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (res != JOptionPane.YES_OPTION)
            return;
        try {
            marksService.deleteMarks(selectedMark.getMarkId());
            showInfo("Marks deleted.");
            clearForm();
            loadMarks();
        } catch (DatabaseException ex) {
            showError(ex.getMessage());
        }
    }

    private void loadMarks() {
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
        SwingWorker<List<Marks>, Void> w = new SwingWorker<>() {
            @Override
            protected List<Marks> doInBackground() throws Exception {
                return marksService.getMarksByStudent(sid);
            }

            @Override
            protected void done() {
                try {
                    currentList = get();
                    refreshTable();
                } catch (Exception e) {
                    showError("Failed to load marks.");
                }
            }
        };
        w.execute();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Marks m : currentList)
            tableModel.addRow(new Object[] { m.getMarkId(), m.getSubject(), m.getSemester(),
                    m.getInternal(), m.getExternal(), m.getTotal(), m.getGrade() });
    }

    private void populateForm() {
        int row = table.getSelectedRow();
        if (row < 0)
            return;
        selectedMark = currentList.get(table.convertRowIndexToModel(row));
        txtSubject.setText(selectedMark.getSubject());
        txtSemester.setText(String.valueOf(selectedMark.getSemester()));
        txtInternal.setText(String.valueOf(selectedMark.getInternal()));
        txtExternal.setText(String.valueOf(selectedMark.getExternal()));
        lblTotal.setText(String.valueOf(selectedMark.getTotal()));
        lblGrade.setText(selectedMark.getGrade());
    }

    private Marks buildFromForm() throws ValidationException {
        String idStr = txtStudentId.getText().trim();
        if (idStr.isEmpty())
            throw new ValidationException("Student ID", "Enter a Student ID.");
        Marks m = new Marks();
        try {
            m.setStudentId(Integer.parseInt(idStr));
        } catch (NumberFormatException e) {
            throw new ValidationException("Student ID", "Student ID must be a number.");
        }
        m.setSubject(txtSubject.getText().trim());
        try {
            m.setSemester(Integer.parseInt(txtSemester.getText().trim()));
        } catch (Exception ignored) {
        }
        try {
            m.setInternal(Integer.parseInt(txtInternal.getText().trim()));
        } catch (NumberFormatException e) {
            throw new ValidationException("Internal Marks", "Internal marks must be a number.");
        }
        try {
            m.setExternal(Integer.parseInt(txtExternal.getText().trim()));
        } catch (NumberFormatException e) {
            throw new ValidationException("External Marks", "External marks must be a number.");
        }
        return m;
    }

    private void clearForm() {
        txtSubject.setText("");
        txtSemester.setText("");
        txtInternal.setText("");
        txtExternal.setText("");
        lblTotal.setText("—");
        lblGrade.setText("—");
        selectedMark = null;
        table.clearSelection();
    }

    private JLabel resultLabel(String init) {
        JLabel l = new JLabel(init);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l.setForeground(new Color(0x34, 0xA8, 0x53));
        return l;
    }

    private void addRow(JPanel p, String lbl, JComponent comp) {
        JLabel l = new JLabel(lbl);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(TEXT_MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l);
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
