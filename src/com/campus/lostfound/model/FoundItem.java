package com.campus.lostfound.model;

import java.sql.Date;

/**
 * Represents a Found item registered on campus.
 */
public class FoundItem extends Item {

    public FoundItem() {
        super();
    }

    public FoundItem(int itemId, int userId, String itemName, String category,
                     String location, Date itemDate, String description, String status) {
        super(itemId, userId, itemName, category, location, itemDate, description, status);
    }

    @Override
    public String getItemType() {
        return "FOUND";
    }

    @Override
    public String getLocationLabel() {
        return "Found Location";
    }
}
