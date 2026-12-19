package com.campus.lostfound.model;

import java.sql.Date;

/**
 * Abstract base class for Lost and Found items.
 * Demonstrates Abstraction, Inheritance, Encapsulation, and Polymorphism.
 */
public abstract class Item {
    private int itemId;
    private int userId;
    private String reporterName;
    private String itemName;
    private String category;
    private String location;
    private Date itemDate;
    private String description;
    private String status;

    public Item() {
    }

    public Item(int itemId, int userId, String itemName, String category,
                String location, Date itemDate, String description, String status) {
        this.itemId = itemId;
        this.userId = userId;
        this.itemName = itemName;
        this.category = category;
        this.location = location;
        this.itemDate = itemDate;
        this.description = description;
        this.status = status;
    }

    public abstract String getItemType();

    public abstract String getLocationLabel();

    public String getSummary() {
        return "[" + getItemType() + "] " + itemName + " (" + category + ") @ " + location;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getReporterName() {
        return reporterName;
    }

    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Date getItemDate() {
        return itemDate;
    }

    public void setItemDate(Date itemDate) {
        this.itemDate = itemDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
