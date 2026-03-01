package com.college;

import com.college.ui.LoginFrame;

import javax.swing.*;

/**
 * Application entry point.
 * Sets system look and feel for better platform integration,
 * then launches the Login screen on the Swing Event Dispatch Thread.
 */
public class Main {

    public static void main(String[] args) {

        // ── Look and Feel ─────────────────────────────────────
        try {
            // Use system L&F; we override colours in code anyway
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fall back to default – non-critical
        }

        // Rendering hints for sharper fonts on Windows
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // ── Launch on EDT ────────────────────────────────────────
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
