package com.campus.lostfound.dao;

import com.campus.lostfound.exception.DatabaseException;
import com.campus.lostfound.model.Item;

import java.util.ArrayList;

public interface ItemDAO {
    boolean addItem(Item item) throws DatabaseException;

    ArrayList<Item> getAllItems() throws DatabaseException;

    ArrayList<Item> getItemsByType(String itemType) throws DatabaseException;

    ArrayList<Item> getItemsByUser(int userId) throws DatabaseException;

    ArrayList<Item> searchItems(String keyword, String category, String itemType) throws DatabaseException;

    boolean updateItemStatus(int itemId, String status) throws DatabaseException;

    boolean deleteItem(int itemId) throws DatabaseException;
}
