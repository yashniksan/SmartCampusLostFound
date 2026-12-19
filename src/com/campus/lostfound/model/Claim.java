package com.campus.lostfound.model;

import java.sql.Timestamp;

/**
 * Represents an ownership claim request submitted for a reported item.
 */
public class Claim {
    private int claimId;
    private int itemId;
    private String itemName;
    private String itemType;
    private int claimantId;
    private String claimantName;
    private String proofDescription;
    private String claimStatus;
    private String adminRemarks;
    private Timestamp claimedAt;

    public Claim() {
    }

    public Claim(int claimId, int itemId, int claimantId, String proofDescription,
                 String claimStatus, String adminRemarks) {
        this.claimId = claimId;
        this.itemId = itemId;
        this.claimantId = claimantId;
        this.proofDescription = proofDescription;
        this.claimStatus = claimStatus;
        this.adminRemarks = adminRemarks;
    }

    public int getClaimId() {
        return claimId;
    }

    public void setClaimId(int claimId) {
        this.claimId = claimId;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    public int getClaimantId() {
        return claimantId;
    }

    public void setClaimantId(int claimantId) {
        this.claimantId = claimantId;
    }

    public String getClaimantName() {
        return claimantName;
    }

    public void setClaimantName(String claimantName) {
        this.claimantName = claimantName;
    }

    public String getProofDescription() {
        return proofDescription;
    }

    public void setProofDescription(String proofDescription) {
        this.proofDescription = proofDescription;
    }

    public String getClaimStatus() {
        return claimStatus;
    }

    public void setClaimStatus(String claimStatus) {
        this.claimStatus = claimStatus;
    }

    public String getAdminRemarks() {
        return adminRemarks;
    }

    public void setAdminRemarks(String adminRemarks) {
        this.adminRemarks = adminRemarks;
    }

    public Timestamp getClaimedAt() {
        return claimedAt;
    }

    public void setClaimedAt(Timestamp claimedAt) {
        this.claimedAt = claimedAt;
    }
}
