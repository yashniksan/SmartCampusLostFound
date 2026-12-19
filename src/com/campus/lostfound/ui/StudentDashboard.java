package com.campus.lostfound.ui;

import com.campus.lostfound.exception.DatabaseException;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.User;
import com.campus.lostfound.service.ClaimService;
import com.campus.lostfound.service.ItemService;
import com.campus.lostfound.service.MatchingService;
import com.campus.lostfound.ui.panels.ClaimsPanel;
import com.campus.lostfound.ui.panels.ReportItemPanel;
import com.campus.lostfound.ui.panels.SearchMatchPanel;
import com.campus.lostfound.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

/**
 * Main Swing dashboard for Student users.
 */
public class StudentDashboard extends JFrame {
    private final User currentUser;
    private final ItemService itemService;
    private final MatchingService matchingService;
    private final ClaimService claimService;

    private SearchMatchPanel searchMatchPanel;
    private ClaimsPanel claimsPanel;
    private DefaultTableModel myItemsModel;

    public StudentDashboard(User currentUser) {
        this.currentUser = currentUser;
        this.itemService = new ItemService();
        this.matchingService = new MatchingService();
        this.claimService = new ClaimService();
        initUI();
    }

    private void initUI() {
        setTitle(currentUser.getDashboardTitle());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 680);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);

        // Top navigation bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.PRIMARY);
        topBar.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel welcomeLbl = new JLabel(currentUser.getWelcomeBanner());
        welcomeLbl.setFont(UITheme.SUBTITLE_FONT);
        welcomeLbl.setForeground(Color.WHITE);

        JButton logoutBtn = UITheme.createButton("Logout", UITheme.DANGER);
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        topBar.add(welcomeLbl, BorderLayout.WEST);
        topBar.add(logoutBtn, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.BOLD_BODY_FONT);

        searchMatchPanel = new SearchMatchPanel(
                currentUser, itemService, matchingService, claimService, false, this::refreshAll);
        claimsPanel = new ClaimsPanel(currentUser, claimService, false, this::refreshAll);

        ReportItemPanel reportLostPanel = new ReportItemPanel(currentUser, "LOST", itemService, this::refreshAll);
        ReportItemPanel reportFoundPanel = new ReportItemPanel(currentUser, "FOUND", itemService, this::refreshAll);

        tabs.addTab("Search & Match Items", searchMatchPanel);
        tabs.addTab("Report Lost Item", reportLostPanel);
        tabs.addTab("Report Found Item", reportFoundPanel);
        tabs.addTab("My Reported Items", createMyItemsPanel());
        tabs.addTab("My Claims", claimsPanel);

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
        loadMyItems();
    }

    private JPanel createMyItemsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UITheme.BG_LIGHT);
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(BorderFactory.createTitledBorder("Items Reported by Me"));

        myItemsModel = new DefaultTableModel(
                new String[]{"ID", "Type", "Item Name", "Category", "Location", "Date", "Status", "Description"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(myItemsModel);
        UITheme.styleTable(table);
        card.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bar.setBackground(UITheme.CARD_BG);
        JButton refreshBtn = UITheme.createButton("Refresh", UITheme.PRIMARY);
        refreshBtn.addActionListener(e -> loadMyItems());
        bar.add(refreshBtn);
        card.add(bar, BorderLayout.SOUTH);

        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private void loadMyItems() {
        try {
            ArrayList<Item> items = itemService.getItemsByUser(currentUser.getUserId());
            myItemsModel.setRowCount(0);
            for (Item item : items) {
                myItemsModel.addRow(new Object[]{
                        item.getItemId(),
                        item.getItemType(),
                        item.getItemName(),
                        item.getCategory(),
                        item.getLocation(),
                        item.getItemDate(),
                        item.getStatus(),
                        item.getDescription()
                });
            }
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshAll() {
        searchMatchPanel.refreshData();
        claimsPanel.refreshData();
        loadMyItems();
    }
}
