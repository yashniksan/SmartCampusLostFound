package com.campus.lostfound.ui.panels;

import com.campus.lostfound.exception.DatabaseException;
import com.campus.lostfound.model.Claim;
import com.campus.lostfound.model.User;
import com.campus.lostfound.service.ClaimService;
import com.campus.lostfound.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

/**
 * Displays claim requests. Students see their own claims; Admins can approve or reject claims.
 */
public class ClaimsPanel extends JPanel {
    private final User currentUser;
    private final ClaimService claimService;
    private final boolean isAdmin;
    private final Runnable onDataChanged;

    private DefaultTableModel model;
    private JTable table;

    public ClaimsPanel(User currentUser, ClaimService claimService, boolean isAdmin, Runnable onDataChanged) {
        this.currentUser = currentUser;
        this.claimService = claimService;
        this.isAdmin = isAdmin;
        this.onDataChanged = onDataChanged;
        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(BorderFactory.createTitledBorder(isAdmin ? "All Claim Requests" : "My Claim Requests"));

        model = new DefaultTableModel(
                new String[]{"Claim ID", "Item ID", "Item Name", "Claimant", "Proof Description", "Status", "Admin Remarks", "Requested At"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        UITheme.styleTable(table);
        card.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        bottomBar.setBackground(UITheme.CARD_BG);

        JButton refreshBtn = UITheme.createButton("Refresh", UITheme.PRIMARY);
        refreshBtn.addActionListener(e -> refreshData());
        bottomBar.add(refreshBtn);

        if (isAdmin) {
            JButton approveBtn = UITheme.createButton("Approve Claim", UITheme.ACCENT);
            JButton rejectBtn = UITheme.createButton("Reject Claim", UITheme.DANGER);

            approveBtn.addActionListener(e -> handleDecision(true));
            rejectBtn.addActionListener(e -> handleDecision(false));

            bottomBar.add(approveBtn);
            bottomBar.add(rejectBtn);
        }

        card.add(bottomBar, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
    }

    public void refreshData() {
        try {
            ArrayList<Claim> claims = isAdmin
                    ? claimService.getAllClaims()
                    : claimService.getClaimsByUser(currentUser.getUserId());

            model.setRowCount(0);
            for (Claim c : claims) {
                model.addRow(new Object[]{
                        c.getClaimId(),
                        c.getItemId(),
                        c.getItemName(),
                        c.getClaimantName(),
                        c.getProofDescription(),
                        c.getClaimStatus(),
                        c.getAdminRemarks(),
                        c.getClaimedAt()
                });
            }
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDecision(boolean approve) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a claim request first.");
            return;
        }
        int claimId = (int) model.getValueAt(row, 0);
        int itemId = (int) model.getValueAt(row, 1);
        String currentStatus = (String) model.getValueAt(row, 5);

        if (!"PENDING".equalsIgnoreCase(currentStatus)) {
            JOptionPane.showMessageDialog(this, "This claim has already been processed (" + currentStatus + ").");
            return;
        }

        String remarks = JOptionPane.showInputDialog(
                this,
                approve ? "Enter approval remarks (optional):" : "Enter rejection reason:",
                approve ? "Approve Claim" : "Reject Claim",
                JOptionPane.PLAIN_MESSAGE
        );
        if (remarks == null) {
            return;
        }

        try {
            if (approve) {
                claimService.approveClaim(claimId, itemId, remarks);
                JOptionPane.showMessageDialog(this, "Claim approved and item marked as CLAIMED.");
            } else {
                claimService.rejectClaim(claimId, remarks);
                JOptionPane.showMessageDialog(this, "Claim rejected.");
            }
            refreshData();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
