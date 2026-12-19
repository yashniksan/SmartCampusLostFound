package com.campus.lostfound.dao.impl;

import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.exception.DatabaseException;
import com.campus.lostfound.model.FoundItem;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.LostItem;
import com.campus.lostfound.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ItemDAOImpl implements ItemDAO {

    private static final String BASE_SELECT =
            "SELECT i.item_id, i.user_id, u.full_name AS reporter_name, i.item_type, "
                    + "i.item_name, i.category, i.location, i.item_date, i.description, i.status "
                    + "FROM items i JOIN users u ON i.user_id = u.user_id ";

    @Override
    public boolean addItem(Item item) throws DatabaseException {
        String sql = "INSERT INTO items (user_id, item_type, item_name, category, location, item_date, description, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item.getUserId());
            ps.setString(2, item.getItemType());
            ps.setString(3, item.getItemName());
            ps.setString(4, item.getCategory());
            ps.setString(5, item.getLocation());
            ps.setDate(6, item.getItemDate());
            ps.setString(7, item.getDescription());
            ps.setString(8, item.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error adding item: " + e.getMessage(), e);
        }
    }

    @Override
    public ArrayList<Item> getAllItems() throws DatabaseException {
        return fetchItems(BASE_SELECT + "ORDER BY i.created_at DESC");
    }

    @Override
    public ArrayList<Item> getItemsByType(String itemType) throws DatabaseException {
        ArrayList<Item> items = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE i.item_type = ? ORDER BY i.created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, itemType);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRowToItem(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error loading items by type: " + e.getMessage(), e);
        }
        return items;
    }

    @Override
    public ArrayList<Item> getItemsByUser(int userId) throws DatabaseException {
        ArrayList<Item> items = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE i.user_id = ? ORDER BY i.created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRowToItem(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error loading user's items: " + e.getMessage(), e);
        }
        return items;
    }

    @Override
    public ArrayList<Item> searchItems(String keyword, String category, String itemType) throws DatabaseException {
        ArrayList<Item> items = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE 1=1 ");
        ArrayList<String> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (LOWER(i.item_name) LIKE ? OR LOWER(i.location) LIKE ? OR LOWER(i.description) LIKE ?) ");
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (category != null && !"ALL".equalsIgnoreCase(category)) {
            sql.append("AND i.category = ? ");
            params.add(category);
        }
        if (itemType != null && !"ALL".equalsIgnoreCase(itemType)) {
            sql.append("AND i.item_type = ? ");
            params.add(itemType);
        }
        sql.append("ORDER BY i.created_at DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRowToItem(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error searching items: " + e.getMessage(), e);
        }
        return items;
    }

    @Override
    public boolean updateItemStatus(int itemId, String status) throws DatabaseException {
        String sql = "UPDATE items SET status = ? WHERE item_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, itemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating item status: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteItem(int itemId) throws DatabaseException {
        String sql = "DELETE FROM items WHERE item_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting item: " + e.getMessage(), e);
        }
    }

    private ArrayList<Item> fetchItems(String sql) throws DatabaseException {
        ArrayList<Item> items = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(mapRowToItem(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error loading items: " + e.getMessage(), e);
        }
        return items;
    }

    private Item mapRowToItem(ResultSet rs) throws SQLException {
        int itemId = rs.getInt("item_id");
        int userId = rs.getInt("user_id");
        String reporterName = rs.getString("reporter_name");
        String itemType = rs.getString("item_type");
        String itemName = rs.getString("item_name");
        String category = rs.getString("category");
        String location = rs.getString("location");
        Date itemDate = rs.getDate("item_date");
        String description = rs.getString("description");
        String status = rs.getString("status");

        Item item = "FOUND".equalsIgnoreCase(itemType)
                ? new FoundItem(itemId, userId, itemName, category, location, itemDate, description, status)
                : new LostItem(itemId, userId, itemName, category, location, itemDate, description, status);
        item.setReporterName(reporterName);
        return item;
    }
}
