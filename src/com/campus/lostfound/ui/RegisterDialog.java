package com.campus.lostfound.ui;

import com.campus.lostfound.exception.AuthenticationException;
import com.campus.lostfound.exception.DatabaseException;
import com.campus.lostfound.exception.ValidationException;
import com.campus.lostfound.service.AuthService;
import com.campus.lostfound.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Modal dialog for new Student registration.
 */
public class RegisterDialog extends JDialog {
    private final AuthService authService;
    private JTextField fullNameField;
    private JTextField usernameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JTextField departmentField;
    private JTextField phoneField;

    public RegisterDialog(JFrame parent, AuthService authService) {
        super(parent, "Student Registration", true);
        this.authService = authService;
        initUI();
    }

    private void initUI() {
        setSize(430, 400);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.CARD_BG);
        panel.setBorder(new EmptyBorder(18, 24, 18, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        fullNameField = new JTextField(18);
        usernameField = new JTextField(18);
        emailField = new JTextField(18);
        passwordField = new JPasswordField(18);
        departmentField = new JTextField(18);
        phoneField = new JTextField(18);

        addRow(panel, gbc, 0, "Full Name *:", fullNameField);
        addRow(panel, gbc, 1, "Username *:", usernameField);
        addRow(panel, gbc, 2, "Email *:", emailField);
        addRow(panel, gbc, 3, "Password *:", passwordField);
        addRow(panel, gbc, 4, "Department:", departmentField);
        addRow(panel, gbc, 5, "Phone:", phoneField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        btnPanel.setBackground(UITheme.CARD_BG);

        JButton cancelBtn = UITheme.createButton("Cancel", UITheme.TEXT_MUTED);
        JButton submitBtn = UITheme.createButton("Register", UITheme.ACCENT);

        cancelBtn.addActionListener(e -> dispose());
        submitBtn.addActionListener(e -> handleRegister());

        btnPanel.add(cancelBtn);
        btnPanel.add(submitBtn);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        setContentPane(panel);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(UITheme.BOLD_BODY_FONT);
        field.setFont(UITheme.BODY_FONT);

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        panel.add(label, gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        panel.add(field, gbc);
    }

    private void handleRegister() {
        try {
            authService.registerStudent(
                    fullNameField.getText(),
                    usernameField.getText(),
                    emailField.getText(),
                    new String(passwordField.getPassword()),
                    departmentField.getText(),
                    phoneField.getText()
            );
            JOptionPane.showMessageDialog(this,
                    "Registration successful! You can now log in.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (ValidationException | AuthenticationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
