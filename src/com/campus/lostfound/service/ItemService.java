package com.campus.lostfound.service;

import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.dao.impl.ItemDAOImpl;
import com.campus.lostfound.exception.DatabaseException;
import com.campus.lostfound.exception.ValidationException;
import com.campus.lostfound.model.FoundItem;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.LostItem;

import java.sql.Date;
import java.util.ArrayList;

/**
 * Manages Lost & Found item reporting, searching (with overloaded methods), and status updates.
 */
public class ItemService {
    private final ItemDAO itemDAO;

    public ItemService() {
        this.itemDAO = new ItemDAOImpl();
    }

    public void reportItem(int userId, String itemType, String itemName, String category,
                           String location, String dateStr, String description)
            throws ValidationException, DatabaseException {
        if (isBlank(itemName) || isBlank(category) || isBlank(location) || isBlank(dateStr)) {
            throw new ValidationException("Item Name, Category, Location, and Date (YYYY-MM-DD) are required.");
        }

        Date parsedDate;
        try {
            parsedDate = Date.valueOf(dateStr.trim());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid date format. Please use YYYY-MM-DD (e.g., 2026-12-18).");
        }

        Item item;
        if ("FOUND".equalsIgnoreCase(itemType)) {
            item = new FoundItem(0, userId, itemName.trim(), category.trim(),
                    location.trim(), parsedDate, safeTrim(description), "OPEN");
        } else {
            item = new LostItem(0, userId, itemName.trim(), category.trim(),
                    location.trim(), parsedDate, safeTrim(description), "OPEN");
        }

        if (!itemDAO.addItem(item)) {
            throw new DatabaseException("Failed to save item report.");
        }
    }

    public ArrayList<Item> getAllItems() throws DatabaseException {
        return itemDAO.getAllItems();
    }

    public ArrayList<Item> getItemsByUser(int userId) throws DatabaseException {
        return itemDAO.getItemsByUser(userId);
    }

    // Overloaded search methods (Compile-time Polymorphism)
    public ArrayList<Item> searchItems(String keyword) throws DatabaseException {
        return itemDAO.searchItems(keyword, "ALL", "ALL");
    }

    public ArrayList<Item> searchItems(String keyword, String category) throws DatabaseException {
        return itemDAO.searchItems(keyword, category, "ALL");
    }

    public ArrayList<Item> searchItems(String keyword, String category, String itemType) throws DatabaseException {
        return itemDAO.searchItems(keyword, category, itemType);
    }

    public boolean updateItemStatus(int itemId, String status) throws DatabaseException {
        return itemDAO.updateItemStatus(itemId, status);
    }

    public boolean deleteItem(int itemId) throws DatabaseException {
        return itemDAO.deleteItem(itemId);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }
}
