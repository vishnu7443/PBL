package com.college.ui;

import com.college.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Main application window after login.
 * Uses CardLayout to switch between module panels.
 * Nav buttons are role-gated at construction time.
 */
public class MainDashboardFrame extends JFrame {

    // ── Colours ───────────────────────────────────────────────
    static final Color BG_DARK = new Color(0x1A, 0x1D, 0x2E);
    static final Color SIDEBAR_BG = new Color(0x12, 0x15, 0x24);
    static final Color CARD_BG = new Color(0x25, 0x29, 0x45);
    static final Color ACCENT = new Color(0x1A, 0x73, 0xE8);
    static final Color ACCENT_HSR = new Color(0x0D, 0x5E, 0xD4);
    static final Color TEXT_WHITE = new Color(0xE8, 0xEA, 0xED);
    static final Color TEXT_MUTED = new Color(0x9A, 0xA0, 0xB4);
    static final Color NAV_HOVER = new Color(0x2C, 0x31, 0x55);
    static final Color NAV_ACTIVE = new Color(0x1A, 0x73, 0xE8);
    static final Font NAV_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font HEAD_FONT = new Font("Segoe UI", Font.BOLD, 15);

    private final User loggedInUser;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    // Panels (lazy-initialised)
    private StudentPanel studentPanel;
    private StaffPanel staffPanel;
    private AttendancePanel attendancePanel;
    private MarksPanel marksPanel;
    private FeePanel feePanel;
    private ReportPanel reportPanel;

    // Panel names
    private static final String P_DASHBOARD = "DASHBOARD";
    private static final String P_STUDENTS = "STUDENTS";
    private static final String P_STAFF = "STAFF";
    private static final String P_ATTENDANCE = "ATTENDANCE";
    private static final String P_MARKS = "MARKS";
    private static final String P_FEES = "FEES";
    private static final String P_REPORTS = "REPORTS";

    private JButton activeNavBtn;

    public MainDashboardFrame(User user) {
        this.loggedInUser = user;
        initUI();
    }

    private void initUI() {
        setTitle("College Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 720);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_DARK);
        setContentPane(root);

        // ── Sidebar ───────────────────────────────────────────
        JPanel sidebar = buildSidebar();
        root.add(sidebar, BorderLayout.WEST);

        // ── Content area ──────────────────────────────────────
        contentPanel.setBackground(BG_DARK);
        root.add(contentPanel, BorderLayout.CENTER);

        // ── Build & register panels ───────────────────────────
        addDashboardCard();
        studentPanel = new StudentPanel(loggedInUser);
        staffPanel = new StaffPanel(loggedInUser);
        attendancePanel = new AttendancePanel(loggedInUser);
        marksPanel = new MarksPanel(loggedInUser);
        feePanel = new FeePanel(loggedInUser);
        reportPanel = new ReportPanel(loggedInUser);

        contentPanel.add(studentPanel, P_STUDENTS);
        contentPanel.add(staffPanel, P_STAFF);
        contentPanel.add(attendancePanel, P_ATTENDANCE);
        contentPanel.add(marksPanel, P_MARKS);
        contentPanel.add(feePanel, P_FEES);
        contentPanel.add(reportPanel, P_REPORTS);

        cardLayout.show(contentPanel, P_DASHBOARD);
    }

    // ── Sidebar ───────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBorder(new EmptyBorder(0, 0, 0, 0));

        // App brand
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 14));
        brand.setBackground(SIDEBAR_BG);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        JLabel ico = new JLabel("🎓");
        ico.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        JLabel brandName = new JLabel("College MS");
        brandName.setFont(new Font("Segoe UI", Font.BOLD, 15));
        brandName.setForeground(TEXT_WHITE);
        brand.add(ico);
        brand.add(brandName);
        sidebar.add(brand);
        sidebar.add(navSeparator());

        // ── Navigation buttons (role-gated) ───────────────────
        JButton btnDash = navBtn("🏠  Dashboard", P_DASHBOARD);
        sidebar.add(btnDash);
        activeNavBtn = btnDash;
        setActive(btnDash);

        if (canAccess("ADMIN", "STAFF")) {
            sidebar.add(navBtn("👤  Students", P_STUDENTS));
            sidebar.add(navBtn("👥  Staff", P_STAFF));
            sidebar.add(navBtn("📋  Attendance", P_ATTENDANCE));
            sidebar.add(navBtn("📝  Marks", P_MARKS));
        } else {
            // STUDENT: view only panels
            sidebar.add(navBtn("📋  Attendance", P_ATTENDANCE));
            sidebar.add(navBtn("📝  Marks", P_MARKS));
        }

        if (canAccess("ADMIN")) {
            sidebar.add(navBtn("💰  Fees", P_FEES));
        } else if (canAccess("STUDENT")) {
            sidebar.add(navBtn("💰  Fees", P_FEES));
        }

        if (canAccess("ADMIN", "STAFF", "STUDENT")) {
            sidebar.add(navBtn("📊  Reports", P_REPORTS));
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(navSeparator());

        // ── User info at bottom ────────────────────────────────
        JPanel userBox = new JPanel(new GridLayout(3, 1, 0, 2));
        userBox.setBackground(SIDEBAR_BG);
        userBox.setBorder(new EmptyBorder(10, 14, 12, 14));
        userBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        JLabel lblUser = new JLabel(loggedInUser.getUsername());
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(TEXT_WHITE);
        JLabel lblRole = new JLabel(loggedInUser.getRole());
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblRole.setForeground(ACCENT);
        JLabel lblDate = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblDate.setForeground(TEXT_MUTED);
        userBox.add(lblUser);
        userBox.add(lblRole);
        userBox.add(lblDate);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnLogout.setBackground(new Color(0xE5, 0x39, 0x35));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setBorderPainted(false);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> {
            int res = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to logout?", "Logout",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (res == JOptionPane.YES_OPTION) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
        sidebar.add(userBox);
        sidebar.add(btnLogout);
        sidebar.add(Box.createVerticalStrut(8));

        return sidebar;
    }

    private JButton navBtn(String text, String panelName) {
        JButton btn = new JButton(text);
        btn.setFont(NAV_FONT);
        btn.setForeground(TEXT_MUTED);
        btn.setBackground(SIDEBAR_BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setBorder(new EmptyBorder(0, 16, 0, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn != activeNavBtn)
                    btn.setBackground(NAV_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (btn != activeNavBtn)
                    btn.setBackground(SIDEBAR_BG);
            }
        });
        btn.addActionListener(e -> {
            if (activeNavBtn != null)
                resetNav(activeNavBtn);
            setActive(btn);
            cardLayout.show(contentPanel, panelName);
        });
        return btn;
    }

    private void setActive(JButton btn) {
        btn.setBackground(NAV_ACTIVE);
        btn.setForeground(Color.WHITE);
        activeNavBtn = btn;
    }

    private void resetNav(JButton btn) {
        btn.setBackground(SIDEBAR_BG);
        btn.setForeground(TEXT_MUTED);
    }

    private JSeparator navSeparator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0x2A, 0x2F, 0x50));
        sep.setBackground(SIDEBAR_BG);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    // ── Dashboard summary card ────────────────────────────────
    private void addDashboardCard() {
        JPanel dash = new JPanel(new BorderLayout());
        dash.setBackground(BG_DARK);
        dash.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel hdr = new JLabel("Welcome, " + loggedInUser.getUsername() + "  (" + loggedInUser.getRole() + ")");
        hdr.setFont(new Font("Segoe UI", Font.BOLD, 22));
        hdr.setForeground(TEXT_WHITE);

        JLabel sub = new JLabel("Enterprise College Management System");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(TEXT_MUTED);

        JPanel top = new JPanel(new GridLayout(2, 1, 0, 6));
        top.setBackground(BG_DARK);
        top.add(hdr);
        top.add(sub);
        dash.add(top, BorderLayout.NORTH);

        // Stat cards row
        JPanel cards = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 18));
        cards.setBackground(BG_DARK);
        cards.add(statCard("👤 Use sidebar", "Navigate", "Select a module from the left panel"));
        cards.add(statCard("🔐 Role", loggedInUser.getRole(), "Your access level"));
        cards.add(statCard("📅 Date", LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")), "Today"));
        dash.add(cards, BorderLayout.CENTER);

        contentPanel.add(dash, P_DASHBOARD);
    }

    private JPanel statCard(String icon, String value, String label) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(new EmptyBorder(20, 24, 20, 24));
        card.setPreferredSize(new Dimension(200, 110));

        JLabel ico = new JLabel(icon);
        ico.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        ico.setForeground(TEXT_MUTED);
        ico.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 18));
        val.setForeground(TEXT_WHITE);
        val.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(ico);
        card.add(Box.createVerticalStrut(6));
        card.add(val);
        card.add(Box.createVerticalStrut(2));
        card.add(lbl);
        return card;
    }

    // ── Role check helper ─────────────────────────────────────
    private boolean canAccess(String... roles) {
        for (String r : roles)
            if (r.equals(loggedInUser.getRole()))
                return true;
        return false;
    }
}
