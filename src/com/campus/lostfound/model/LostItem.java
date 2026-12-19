package com.campus.lostfound.model;

import java.sql.Date;

/**
 * Represents a Lost item reported by a student or staff member.
 */
public class LostItem extends Item {

    public LostItem() {
        super();
    }

    public LostItem(int itemId, int userId, String itemName, String category,
                    String location, Date itemDate, String description, String status) {
        super(itemId, userId, itemName, category, location, itemDate, description, status);
    }

    @Override
    public String getItemType() {
        return "LOST";
    }

    @Override
    public String getLocationLabel() {
        return "Lost Location";
    }
}
