package com.college.ui;

import com.college.exception.DatabaseException;
import com.college.exception.ValidationException;
import com.college.model.Department;
import com.college.model.Staff;
import com.college.model.User;
import com.college.service.DepartmentService;
import com.college.service.StaffService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static com.college.ui.MainDashboardFrame.*;

/**
 * Staff management panel. Add/Update/Delete restricted to ADMIN only.
 */
public class StaffPanel extends JPanel {

    private final User loggedInUser;
    private final StaffService staffService = new StaffService();
    private final DepartmentService departmentService = new DepartmentService();

    private JTextField txtName, txtEmail, txtPhone, txtSubject, txtDesignation, txtUsername, txtPassword;
    private JComboBox<Department> cboDept;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;

    private JTable table;
    private DefaultTableModel tableModel;
    private Staff selectedStaff;
    private List<Staff> currentList = new ArrayList<>();

    public StaffPanel(User user) {
        this.loggedInUser = user;
        initUI();
        loadStaff();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 0));
        setBackground(BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel header = new JLabel("Staff Management");
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(TEXT_WHITE);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        add(header, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildFormPanel(), buildTablePanel());
        split.setDividerLocation(320);
        split.setBackground(BG_DARK);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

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
            showError("Could not load departments.");
        }
        cboDept = new JComboBox<>(depts.toArray(new Department[0]));
        styleCombo(cboDept);

        txtName = formField();
        txtEmail = formField();
        txtPhone = formField();
        txtSubject = formField();
        txtDesignation = formField();
        txtUsername = formField();
        txtPassword = formField();

        addRow(panel, "Full Name *", txtName);
        addRow(panel, "Email *", txtEmail);
        addRow(panel, "Phone *", txtPhone);
        addRow(panel, "Department *", cboDept);
        addRow(panel, "Subject", txtSubject);
        addRow(panel, "Designation", txtDesignation);
        addRow(panel, "── Login Account ──", null);
        addRow(panel, "Username *", txtUsername);
        addRow(panel, "Password *", txtPassword);

        panel.add(Box.createVerticalStrut(16));

        btnAdd = actionBtn("Add Staff", ACCENT);
        btnUpdate = actionBtn("Update", new Color(0x34, 0xA8, 0x53));
        btnDelete = actionBtn("Delete", new Color(0xE5, 0x39, 0x35));
        btnClear = actionBtn("Clear", new Color(0x60, 0x60, 0x80));

        btnAdd.addActionListener(e -> addStaff());
        btnUpdate.addActionListener(e -> updateStaff());
        btnDelete.addActionListener(e -> deleteStaff());
        btnClear.addActionListener(e -> clearForm());

        btnAdd.setEnabled(isAdmin);
        btnUpdate.setEnabled(isAdmin);
        btnDelete.setEnabled(isAdmin);

        JPanel r1 = rowOf(btnAdd, btnClear);
        JPanel r2 = rowOf(btnUpdate, btnDelete);
        panel.add(r1);
        panel.add(Box.createVerticalStrut(6));
        panel.add(r2);
        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(0, 10, 0, 0));

        String[] cols = { "ID", "Name", "Email", "Phone", "Department", "Subject", "Designation" };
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

        JButton btnRefresh = new JButton("↺ Refresh");
        btnRefresh.setBackground(new Color(0x60, 0x60, 0x80));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBorderPainted(false);
        btnRefresh.addActionListener(e -> loadStaff());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(BG_DARK);
        top.add(btnRefresh);
        panel.add(top, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(CARD_BG);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0x3E, 0x44, 0x66)));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void addStaff() {
        try {
            Staff st = buildFromForm();
            staffService.addStaff(st, txtUsername.getText().trim(), txtPassword.getText().trim());
            showInfo("Staff member added successfully.");
            clearForm();
            loadStaff();
        } catch (ValidationException | DatabaseException ex) {
            showError(ex.getMessage());
        }
    }

    private void updateStaff() {
        if (selectedStaff == null) {
            showError("Select a staff member first.");
            return;
        }
        try {
            Staff st = buildFromForm();
            st.setStaffId(selectedStaff.getStaffId());
            staffService.updateStaff(st);
            showInfo("Staff updated.");
            clearForm();
            loadStaff();
        } catch (ValidationException | DatabaseException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteStaff() {
        if (selectedStaff == null) {
            showError("Select a staff member to delete.");
            return;
        }
        int res = JOptionPane.showConfirmDialog(this, "Delete staff: " + selectedStaff.getName() + "?",
                "Confirm", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (res != JOptionPane.YES_OPTION)
            return;
        try {
            staffService.deleteStaff(selectedStaff.getStaffId());
            showInfo("Staff deleted.");
            clearForm();
            loadStaff();
        } catch (DatabaseException ex) {
            showError(ex.getMessage());
        }
    }

    private void loadStaff() {
        SwingWorker<List<Staff>, Void> w = new SwingWorker<>() {
            @Override
            protected List<Staff> doInBackground() throws Exception {
                return staffService.getAllStaff();
            }

            @Override
            protected void done() {
                try {
                    currentList = get();
                    refreshTable();
                } catch (Exception e) {
                    showError("Failed to load staff.");
                }
            }
        };
        w.execute();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Staff s : currentList)
            tableModel.addRow(new Object[] { s.getStaffId(), s.getName(), s.getEmail(),
                    s.getPhone(), s.getDeptName(), s.getSubject(), s.getDesignation() });
    }

    private void populateForm() {
        int row = table.getSelectedRow();
        if (row < 0)
            return;
        selectedStaff = currentList.get(table.convertRowIndexToModel(row));
        txtName.setText(selectedStaff.getName());
        txtEmail.setText(selectedStaff.getEmail());
        txtPhone.setText(selectedStaff.getPhone());
        txtSubject.setText(selectedStaff.getSubject() != null ? selectedStaff.getSubject() : "");
        txtDesignation.setText(selectedStaff.getDesignation() != null ? selectedStaff.getDesignation() : "");
        for (int i = 0; i < cboDept.getItemCount(); i++)
            if (cboDept.getItemAt(i).getDeptId() == selectedStaff.getDeptId()) {
                cboDept.setSelectedIndex(i);
                break;
            }
        txtUsername.setText("");
        txtPassword.setText("");
    }

    private Staff buildFromForm() {
        Staff st = new Staff();
        st.setName(txtName.getText().trim());
        st.setEmail(txtEmail.getText().trim());
        st.setPhone(txtPhone.getText().trim());
        Department dept = (Department) cboDept.getSelectedItem();
        if (dept != null)
            st.setDeptId(dept.getDeptId());
        st.setSubject(txtSubject.getText().trim());
        st.setDesignation(txtDesignation.getText().trim());
        return st;
    }

    private void clearForm() {
        txtName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        txtSubject.setText("");
        txtDesignation.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        if (cboDept.getItemCount() > 0)
            cboDept.setSelectedIndex(0);
        selectedStaff = null;
        table.clearSelection();
    }

    // ── UI helpers reused from StudentPanel style ──────────────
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
        if (comp != null) {
            comp.setAlignmentX(Component.LEFT_ALIGNMENT);
            comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            p.add(comp);
            p.add(Box.createVerticalStrut(8));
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

    private void styleCombo(JComboBox<?> cb) {
        cb.setBackground(new Color(0x2E, 0x33, 0x55));
        cb.setForeground(TEXT_WHITE);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    }

    private JButton actionBtn(String t, Color bg) {
        JButton b = new JButton(t);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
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
        t.setAutoCreateRowSorter(true);
        return t;
    }

    private void showError(String m) {
        JOptionPane.showMessageDialog(this, m, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String m) {
        JOptionPane.showMessageDialog(this, m, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
