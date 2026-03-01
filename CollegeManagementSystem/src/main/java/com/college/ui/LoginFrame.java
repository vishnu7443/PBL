package com.college.ui;

import com.college.exception.AuthenticationException;
import com.college.exception.DatabaseException;
import com.college.model.User;
import com.college.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * Login screen – the application entry point.
 * Validates credentials via AuthService and opens the dashboard on success.
 */
public class LoginFrame extends JFrame {

    private static final Color BG_DARK = new Color(0x1A, 0x1D, 0x2E);
    private static final Color CARD_BG = new Color(0x25, 0x29, 0x45);
    private static final Color ACCENT = new Color(0x1A, 0x73, 0xE8);
    private static final Color TEXT_WHITE = new Color(0xE8, 0xEA, 0xED);
    private static final Color TEXT_MUTED = new Color(0x9A, 0xA0, 0xB4);
    private static final Color FIELD_BG = new Color(0x2E, 0x33, 0x55);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FIELD_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BTN_FONT = new Font("Segoe UI", Font.BOLD, 14);

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JLabel lblStatus;
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        initUI();
    }

    private void initUI() {
        setTitle("College Management System – Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 520);
        setLocationRelativeTo(null);
        setResizable(false);

        // ── Root panel ───────────────────────────────────────────
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(BG_DARK);
        setContentPane(root);

        // ── Card panel ───────────────────────────────────────────
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(new EmptyBorder(40, 48, 40, 48));
        card.setPreferredSize(new Dimension(360, 420));

        // Logo / title
        JLabel logo = new JLabel("🎓", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("College MS", SwingConstants.CENTER);
        title.setFont(TITLE_FONT);
        title.setForeground(TEXT_WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to your account", SwingConstants.CENTER);
        subtitle.setFont(LABEL_FONT);
        subtitle.setForeground(TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(logo);
        card.add(Box.createVerticalStrut(8));
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(32));

        // Username
        card.add(fieldLabel("Username"));
        card.add(Box.createVerticalStrut(6));
        txtUsername = styledTextField();
        card.add(txtUsername);
        card.add(Box.createVerticalStrut(18));

        // Password
        card.add(fieldLabel("Password"));
        card.add(Box.createVerticalStrut(6));
        txtPassword = new JPasswordField();
        styleTextField(txtPassword);
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(28));

        // Login button
        btnLogin = new JButton("Sign In");
        btnLogin.setFont(BTN_FONT);
        btnLogin.setBackground(ACCENT);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.addActionListener(e -> performLogin());
        // Hover effect
        btnLogin.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnLogin.setBackground(new Color(0x0D, 0x5E, 0xD4));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnLogin.setBackground(ACCENT);
            }
        });
        card.add(btnLogin);
        card.add(Box.createVerticalStrut(14));

        // Status label
        lblStatus = new JLabel("", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatus.setForeground(new Color(0xFF, 0x5A, 0x5A));
        lblStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblStatus);

        root.add(card);

        // Enter key triggers login
        getRootPane().setDefaultButton(btnLogin);
    }

    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(LABEL_FONT);
        lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField styledTextField() {
        JTextField tf = new JTextField();
        styleTextField(tf);
        return tf;
    }

    private void styleTextField(JTextField tf) {
        tf.setFont(FIELD_FONT);
        tf.setBackground(FIELD_BG);
        tf.setForeground(TEXT_WHITE);
        tf.setCaretColor(TEXT_WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x3E, 0x44, 0x66), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
    }

    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        btnLogin.setEnabled(false);
        btnLogin.setText("Signing in...");
        lblStatus.setText("");

        // Run in background thread to avoid freezing UI
        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                return authService.login(username, password);
            }

            @Override
            protected void done() {
                btnLogin.setEnabled(true);
                btnLogin.setText("Sign In");
                try {
                    User user = get();
                    openDashboard(user);
                } catch (java.util.concurrent.ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    if (cause instanceof AuthenticationException)
                        lblStatus.setText(cause.getMessage());
                    else if (cause instanceof DatabaseException)
                        lblStatus.setText("Database error. Check connection.");
                    else
                        lblStatus.setText("Unexpected error. Please try again.");
                } catch (Exception ex) {
                    lblStatus.setText("Unexpected error. Please try again.");
                }
            }
        };
        worker.execute();
    }

    private void openDashboard(User user) {
        SwingUtilities.invokeLater(() -> {
            MainDashboardFrame dashboard = new MainDashboardFrame(user);
            dashboard.setVisible(true);
            this.dispose();
        });
    }
}
