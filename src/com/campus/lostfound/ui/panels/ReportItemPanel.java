package com.campus.lostfound.ui.panels;

import com.campus.lostfound.exception.DatabaseException;
import com.campus.lostfound.exception.ValidationException;
import com.campus.lostfound.model.User;
import com.campus.lostfound.service.ItemService;
import com.campus.lostfound.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;

/**
 * Reusable Swing form panel for reporting either a LOST or FOUND item.
 */
public class ReportItemPanel extends JPanel {
    private final User currentUser;
    private final String itemType;
    private final ItemService itemService;
    private final Runnable onItemAdded;

    private JTextField itemNameField;
    private JComboBox<String> categoryCombo;
    private JTextField locationField;
    private JTextField dateField;
    private JTextArea descriptionArea;

    public ReportItemPanel(User currentUser, String itemType, ItemService itemService, Runnable onItemAdded) {
        this.currentUser = currentUser;
        this.itemType = itemType;
        this.itemService = itemService;
        this.onItemAdded = onItemAdded;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(18, 24, 18, 24));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(new EmptyBorder(20, 28, 20, 28));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        boolean isFound = "FOUND".equalsIgnoreCase(itemType);
        JLabel header = new JLabel(isFound ? "Register a Found Item" : "Report a Lost Item");
        header.setFont(UITheme.TITLE_FONT);
        header.setForeground(isFound ? UITheme.ACCENT : UITheme.PRIMARY);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(header, gbc);
        gbc.gridwidth = 1;

        itemNameField = new JTextField(24);
        categoryCombo = new JComboBox<>(UITheme.ITEM_CATEGORIES);
        locationField = new JTextField(24);
        dateField = new JTextField(LocalDate.now().toString(), 24);
        descriptionArea = new JTextArea(4, 24);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(UITheme.BODY_FONT);

        addRow(card, gbc, 1, "Item Name *:", itemNameField);
        addRow(card, gbc, 2, "Category *:", categoryCombo);
        addRow(card, gbc, 3, isFound ? "Found Location *:" : "Lost Location *:", locationField);
        addRow(card, gbc, 4, (isFound ? "Found Date" : "Lost Date") + " (YYYY-MM-DD) *:", dateField);

        JLabel descLbl = new JLabel("Description / Identifying Marks:");
        descLbl.setFont(UITheme.BOLD_BODY_FONT);
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.3; gbc.anchor = GridBagConstraints.NORTHWEST;
        card.add(descLbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        card.add(new JScrollPane(descriptionArea), gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        btnRow.setBackground(UITheme.CARD_BG);

        JButton clearBtn = UITheme.createButton("Clear", UITheme.TEXT_MUTED);
        JButton submitBtn = UITheme.createButton(
                isFound ? "Register Found Item" : "Submit Lost Report",
                isFound ? UITheme.ACCENT : UITheme.PRIMARY
        );

        clearBtn.addActionListener(e -> clearForm());
        submitBtn.addActionListener(e -> handleSubmit());

        btnRow.add(clearBtn);
        btnRow.add(submitBtn);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        card.add(btnRow, gbc);

        add(card, BorderLayout.NORTH);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(UITheme.BOLD_BODY_FONT);
        field.setFont(UITheme.BODY_FONT);

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3; gbc.anchor = GridBagConstraints.WEST;
        panel.add(label, gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        panel.add(field, gbc);
    }

    private void handleSubmit() {
        try {
            itemService.reportItem(
                    currentUser.getUserId(),
                    itemType,
                    itemNameField.getText(),
                    (String) categoryCombo.getSelectedItem(),
                    locationField.getText(),
                    dateField.getText(),
                    descriptionArea.getText()
            );
            JOptionPane.showMessageDialog(this,
                    itemType + " item reported successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            if (onItemAdded != null) {
                onItemAdded.run();
            }
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        itemNameField.setText("");
        categoryCombo.setSelectedIndex(0);
        locationField.setText("");
        dateField.setText(LocalDate.now().toString());
        descriptionArea.setText("");
    }
}
