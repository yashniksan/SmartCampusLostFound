package com.campus.lostfound.ui;

import com.campus.lostfound.exception.DatabaseException;
import com.campus.lostfound.model.Claim;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.User;
import com.campus.lostfound.service.AuthService;
import com.campus.lostfound.service.ClaimService;
import com.campus.lostfound.service.ItemService;
import com.campus.lostfound.service.MatchingService;
import com.campus.lostfound.ui.panels.AdminUsersPanel;
import com.campus.lostfound.ui.panels.ClaimsPanel;
import com.campus.lostfound.ui.panels.SearchMatchPanel;
import com.campus.lostfound.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;

/**
 * Main Swing dashboard for Administrator users.
 */
public class AdminDashboard extends JFrame {
    private final User currentUser;
    private final AuthService authService;
    private final ItemService itemService;
    private final MatchingService matchingService;
    private final ClaimService claimService;

    private JLabel statsLabel;
    private SearchMatchPanel searchMatchPanel;
    private ClaimsPanel claimsPanel;
    private AdminUsersPanel usersPanel;

    public AdminDashboard(User currentUser) {
        this.currentUser = currentUser;
        this.authService = new AuthService();
        this.itemService = new ItemService();
        this.matchingService = new MatchingService();
        this.claimService = new ClaimService();
        initUI();
        refreshStats();
    }

    private void initUI() {
        setTitle(currentUser.getDashboardTitle());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 720);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);

        // Top bar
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

        // Summary stats bar
        JPanel statsBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        statsBar.setBackground(new Color(229, 231, 235));
        statsLabel = new JLabel("Loading campus statistics...");
        statsLabel.setFont(UITheme.BOLD_BODY_FONT);
        statsLabel.setForeground(UITheme.TEXT_DARK);
        statsBar.add(statsLabel);

        JPanel northContainer = new JPanel(new BorderLayout());
        northContainer.add(topBar, BorderLayout.NORTH);
        northContainer.add(statsBar, BorderLayout.SOUTH);
        root.add(northContainer, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.BOLD_BODY_FONT);

        searchMatchPanel = new SearchMatchPanel(
                currentUser, itemService, matchingService, claimService, true, this::refreshAll);
        claimsPanel = new ClaimsPanel(currentUser, claimService, true, this::refreshAll);
        usersPanel = new AdminUsersPanel(authService);

        tabs.addTab("Manage Items & Matching", searchMatchPanel);
        tabs.addTab("Verify Claim Requests", claimsPanel);
        tabs.addTab("Manage Users", usersPanel);

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void refreshStats() {
        try {
            ArrayList<Item> items = itemService.getAllItems();
            ArrayList<Claim> claims = claimService.getAllClaims();

            long lostCount = items.stream().filter(i -> "LOST".equalsIgnoreCase(i.getItemType())).count();
            long foundCount = items.stream().filter(i -> "FOUND".equalsIgnoreCase(i.getItemType())).count();
            long claimedCount = items.stream().filter(i -> "CLAIMED".equalsIgnoreCase(i.getStatus())).count();
            long pendingClaims = claims.stream().filter(c -> "PENDING".equalsIgnoreCase(c.getClaimStatus())).count();

            statsLabel.setText(String.format(
                    "Total Lost: %d   |   Total Found: %d   |   Items Claimed: %d   |   Pending Claims: %d",
                    lostCount, foundCount, claimedCount, pendingClaims
            ));
        } catch (DatabaseException ignored) {
            statsLabel.setText("Unable to load statistics.");
        }
    }

    private void refreshAll() {
        searchMatchPanel.refreshData();
        claimsPanel.refreshData();
        usersPanel.refreshData();
        refreshStats();
    }
}
