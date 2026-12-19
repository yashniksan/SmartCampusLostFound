package com.campus.lostfound.ui.panels;

import com.campus.lostfound.exception.DatabaseException;
import com.campus.lostfound.exception.ValidationException;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.MatchResult;
import com.campus.lostfound.model.User;
import com.campus.lostfound.service.ClaimService;
import com.campus.lostfound.service.ItemService;
import com.campus.lostfound.service.MatchingService;
import com.campus.lostfound.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

/**
 * Search & Smart Item Matching panel for both Students and Admins.
 */
public class SearchMatchPanel extends JPanel {
    private final User currentUser;
    private final ItemService itemService;
    private final MatchingService matchingService;
    private final ClaimService claimService;
    private final boolean isAdmin;
    private final Runnable onDataChanged;

    private JTextField searchField;
    private JComboBox<String> categoryFilter;
    private JComboBox<String> typeFilter;
    private DefaultTableModel itemsModel;
    private JTable itemsTable;
    private DefaultTableModel matchModel;

    public SearchMatchPanel(User currentUser, ItemService itemService,
                            MatchingService matchingService, ClaimService claimService,
                            boolean isAdmin, Runnable onDataChanged) {
        this.currentUser = currentUser;
        this.itemService = itemService;
        this.matchingService = matchingService;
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

        // Top search bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterBar.setBackground(UITheme.CARD_BG);

        searchField = new JTextField(18);
        searchField.setFont(UITheme.BODY_FONT);

        String[] categories = new String[UITheme.ITEM_CATEGORIES.length + 1];
        categories[0] = "ALL";
        System.arraycopy(UITheme.ITEM_CATEGORIES, 0, categories, 1, UITheme.ITEM_CATEGORIES.length);
        categoryFilter = new JComboBox<>(categories);

        typeFilter = new JComboBox<>(new String[]{"ALL", "LOST", "FOUND"});

        JButton searchBtn = UITheme.createButton("Search", UITheme.PRIMARY);
        JButton resetBtn = UITheme.createButton("Reset", UITheme.TEXT_MUTED);

        searchBtn.addActionListener(e -> loadItems());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            categoryFilter.setSelectedIndex(0);
            typeFilter.setSelectedIndex(0);
            refreshData();
        });

        filterBar.add(new JLabel("Keyword:"));
        filterBar.add(searchField);
        filterBar.add(new JLabel("Category:"));
        filterBar.add(categoryFilter);
        filterBar.add(new JLabel("Type:"));
        filterBar.add(typeFilter);
        filterBar.add(searchBtn);
        filterBar.add(resetBtn);

        add(filterBar, BorderLayout.NORTH);

        // Split pane: Top = Items Table, Bottom = Smart Matches Table
        itemsModel = new DefaultTableModel(
                new String[]{"ID", "Type", "Item Name", "Category", "Location", "Date", "Status", "Reported By", "Description"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        itemsTable = new JTable(itemsModel);
        UITheme.styleTable(itemsTable);

        JPanel itemsContainer = new JPanel(new BorderLayout(6, 6));
        itemsContainer.setBackground(UITheme.CARD_BG);
        itemsContainer.setBorder(BorderFactory.createTitledBorder("Reported Lost & Found Items"));
        itemsContainer.add(new JScrollPane(itemsTable), BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        actionBar.setBackground(UITheme.CARD_BG);

        if (!isAdmin) {
            JButton claimBtn = UITheme.createButton("Submit Claim for Selected Item", UITheme.ACCENT);
            claimBtn.addActionListener(e -> handleClaimSelected());
            actionBar.add(claimBtn);
        } else {
            JButton markMatchedBtn = UITheme.createButton("Mark MATCHED", UITheme.WARNING);
            JButton markClaimedBtn = UITheme.createButton("Mark CLAIMED", UITheme.ACCENT);
            JButton deleteBtn = UITheme.createButton("Delete Item", UITheme.DANGER);

            markMatchedBtn.addActionListener(e -> updateSelectedStatus("MATCHED"));
            markClaimedBtn.addActionListener(e -> updateSelectedStatus("CLAIMED"));
            deleteBtn.addActionListener(e -> deleteSelectedItem());

            actionBar.add(markMatchedBtn);
            actionBar.add(markClaimedBtn);
            actionBar.add(deleteBtn);
        }
        itemsContainer.add(actionBar, BorderLayout.SOUTH);

        matchModel = new DefaultTableModel(
                new String[]{"Score %", "Lost ID", "Lost Item", "Lost Location", "Found ID", "Found Item", "Found Location", "Match Reason"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable matchTable = new JTable(matchModel);
        UITheme.styleTable(matchTable);

        JPanel matchContainer = new JPanel(new BorderLayout());
        matchContainer.setBackground(UITheme.CARD_BG);
        matchContainer.setBorder(BorderFactory.createTitledBorder("Smart Item Matching Suggestions (Lost <-> Found)"));
        matchContainer.add(new JScrollPane(matchTable), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, itemsContainer, matchContainer);
        splitPane.setResizeWeight(0.62);
        add(splitPane, BorderLayout.CENTER);
    }

    public void refreshData() {
        loadItems();
        loadMatches();
    }

    private void loadItems() {
        try {
            ArrayList<Item> items = itemService.searchItems(
                    searchField.getText(),
                    (String) categoryFilter.getSelectedItem(),
                    (String) typeFilter.getSelectedItem()
            );
            itemsModel.setRowCount(0);
            for (Item item : items) {
                itemsModel.addRow(new Object[]{
                        item.getItemId(),
                        item.getItemType(),
                        item.getItemName(),
                        item.getCategory(),
                        item.getLocation(),
                        item.getItemDate(),
                        item.getStatus(),
                        item.getReporterName(),
                        item.getDescription()
                });
            }
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadMatches() {
        try {
            ArrayList<MatchResult> matches = matchingService.findPossibleMatches();
            matchModel.setRowCount(0);
            for (MatchResult m : matches) {
                matchModel.addRow(new Object[]{
                        m.getMatchScore() + "%",
                        m.getLostItem().getItemId(),
                        m.getLostItem().getItemName(),
                        m.getLostItem().getLocation(),
                        m.getFoundItem().getItemId(),
                        m.getFoundItem().getItemName(),
                        m.getFoundItem().getLocation(),
                        m.getMatchReason()
                });
            }
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Matching Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleClaimSelected() {
        int row = itemsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item from the table first.");
            return;
        }
        int itemId = (int) itemsModel.getValueAt(row, 0);
        String type = (String) itemsModel.getValueAt(row, 1);
        String itemName = (String) itemsModel.getValueAt(row, 2);
        String status = (String) itemsModel.getValueAt(row, 6);

        if (!"FOUND".equalsIgnoreCase(type)) {
            JOptionPane.showMessageDialog(this, "You can only submit ownership claims on FOUND items.");
            return;
        }
        if ("CLAIMED".equalsIgnoreCase(status) || "CLOSED".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "This item has already been claimed or closed.");
            return;
        }

        String proof = JOptionPane.showInputDialog(
                this,
                "Describe proof of ownership for \"" + itemName + "\" (serial number, marks, contents):",
                "Submit Ownership Claim",
                JOptionPane.PLAIN_MESSAGE
        );
        if (proof == null) {
            return;
        }

        try {
            claimService.submitClaim(itemId, currentUser.getUserId(), proof);
            JOptionPane.showMessageDialog(this, "Claim submitted! Admin will verify your request.");
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateSelectedStatus(String newStatus) {
        int row = itemsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item first.");
            return;
        }
        int itemId = (int) itemsModel.getValueAt(row, 0);
        try {
            itemService.updateItemStatus(itemId, newStatus);
            refreshData();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedItem() {
        int row = itemsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item to delete.");
            return;
        }
        int itemId = (int) itemsModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete item #" + itemId + " permanently?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            itemService.deleteItem(itemId);
            refreshData();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
