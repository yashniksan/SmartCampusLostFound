package com.campus.lostfound.ui;

import com.campus.lostfound.exception.AuthenticationException;
import com.campus.lostfound.exception.DatabaseException;
import com.campus.lostfound.exception.ValidationException;
import com.campus.lostfound.model.User;
import com.campus.lostfound.service.AuthService;
import com.campus.lostfound.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Application entry point GUI for Student and Admin login.
 */
public class LoginFrame extends JFrame {
    private final AuthService authService;
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        this.authService = new AuthService();
        initUI();
    }

    private void initUI() {
        setTitle("Smart Campus Lost & Found System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 420);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);

        // Header banner
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel titleLabel = new JLabel("Smart Campus Lost & Found", SwingConstants.CENTER);
        titleLabel.setFont(UITheme.TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);

        JLabel subLabel = new JLabel("Report, Search & Recover Campus Belongings", SwingConstants.CENTER);
        subLabel.setFont(UITheme.BODY_FONT);
        subLabel.setForeground(new Color(219, 234, 254));

        header.add(titleLabel);
        header.add(subLabel);
        root.add(header, BorderLayout.NORTH);

        // Form card
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UITheme.CARD_BG);
        formPanel.setBorder(new EmptyBorder(24, 32, 20, 32));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel userLbl = new JLabel("Username:");
        userLbl.setFont(UITheme.BOLD_BODY_FONT);
        usernameField = new JTextField(18);
        usernameField.setFont(UITheme.BODY_FONT);

        JLabel passLbl = new JLabel("Password:");
        passLbl.setFont(UITheme.BOLD_BODY_FONT);
        passwordField = new JPasswordField(18);
        passwordField.setFont(UITheme.BODY_FONT);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        formPanel.add(userLbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        formPanel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        formPanel.add(passLbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        formPanel.add(passwordField, gbc);

        // Action buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        btnPanel.setBackground(UITheme.CARD_BG);

        JButton loginBtn = UITheme.createButton("Login", UITheme.PRIMARY);
        JButton registerBtn = UITheme.createButton("Student Register", UITheme.ACCENT);

        loginBtn.addActionListener(e -> handleLogin());
        registerBtn.addActionListener(e -> new RegisterDialog(this, authService).setVisible(true));
        getRootPane().setDefaultButton(loginBtn);

        btnPanel.add(loginBtn);
        btnPanel.add(registerBtn);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);

        JLabel demoHint = new JLabel(
                "<html><center>Demo Accounts:<br/>Admin: <b>admin</b> / <b>admin123</b> &nbsp;|&nbsp; Student: <b>arun</b> / <b>student123</b></center></html>",
                SwingConstants.CENTER
        );
        demoHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        demoHint.setForeground(UITheme.TEXT_MUTED);
        gbc.gridy = 3;
        formPanel.add(demoHint, gbc);

        root.add(formPanel, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try {
            User user = authService.login(username, password);
            dispose();
            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                new AdminDashboard(user).setVisible(true);
            } else {
                new StudentDashboard(user).setVisible(true);
            }
        } catch (ValidationException | AuthenticationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Failed", JOptionPane.WARNING_MESSAGE);
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
