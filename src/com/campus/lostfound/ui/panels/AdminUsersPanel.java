package com.campus.lostfound.ui.panels;

import com.campus.lostfound.exception.DatabaseException;
import com.campus.lostfound.model.User;
import com.campus.lostfound.service.AuthService;
import com.campus.lostfound.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

/**
 * Admin panel to view registered users and remove student accounts if needed.
 */
public class AdminUsersPanel extends JPanel {
    private final AuthService authService;
    private DefaultTableModel model;
    private JTable table;

    public AdminUsersPanel(AuthService authService) {
        this.authService = authService;
        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(BorderFactory.createTitledBorder("Registered Campus Users"));

        model = new DefaultTableModel(
                new String[]{"User ID", "Full Name", "Username", "Email", "Role", "Department", "Phone"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        UITheme.styleTable(table);
        card.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        bar.setBackground(UITheme.CARD_BG);

        JButton refreshBtn = UITheme.createButton("Refresh", UITheme.PRIMARY);
        JButton deleteBtn = UITheme.createButton("Remove Selected Student", UITheme.DANGER);

        refreshBtn.addActionListener(e -> refreshData());
        deleteBtn.addActionListener(e -> deleteSelectedUser());

        bar.add(refreshBtn);
        bar.add(deleteBtn);
        card.add(bar, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }

    public void refreshData() {
        try {
            ArrayList<User> users = authService.getAllUsers();
            model.setRowCount(0);
            for (User u : users) {
                model.addRow(new Object[]{
                        u.getUserId(),
                        u.getFullName(),
                        u.getUsername(),
                        u.getEmail(),
                        u.getRole(),
                        u.getDepartment(),
                        u.getPhone()
                });
            }
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedUser() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user first.");
            return;
        }
        int userId = (int) model.getValueAt(row, 0);
        String role = (String) model.getValueAt(row, 4);
        if ("ADMIN".equalsIgnoreCase(role)) {
            JOptionPane.showMessageDialog(this, "Administrator accounts cannot be deleted.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete user #" + userId + " and their associated reports/claims?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            authService.deleteUser(userId);
            refreshData();
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
