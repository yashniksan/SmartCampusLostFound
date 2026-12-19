package com.campus.lostfound.service;

import com.campus.lostfound.dao.ClaimDAO;
import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.dao.impl.ClaimDAOImpl;
import com.campus.lostfound.dao.impl.ItemDAOImpl;
import com.campus.lostfound.exception.DatabaseException;
import com.campus.lostfound.exception.ValidationException;
import com.campus.lostfound.model.Claim;

import java.util.ArrayList;

/**
 * Handles claim submission, user claim history, and admin claim verification.
 */
public class ClaimService {
    private final ClaimDAO claimDAO;
    private final ItemDAO itemDAO;

    public ClaimService() {
        this.claimDAO = new ClaimDAOImpl();
        this.itemDAO = new ItemDAOImpl();
    }

    public void submitClaim(int itemId, int claimantId, String proofDescription)
            throws ValidationException, DatabaseException {
        if (proofDescription == null || proofDescription.trim().length() < 5) {
            throw new ValidationException("Please provide ownership proof details (at least 5 characters).");
        }
        if (claimDAO.hasPendingClaim(itemId, claimantId)) {
            throw new ValidationException("You already have a pending claim for this item.");
        }
        Claim claim = new Claim(0, itemId, claimantId, proofDescription.trim(), "PENDING", "");
        if (!claimDAO.submitClaim(claim)) {
            throw new DatabaseException("Failed to submit claim request.");
        }
    }

    public ArrayList<Claim> getAllClaims() throws DatabaseException {
        return claimDAO.getAllClaims();
    }

    public ArrayList<Claim> getClaimsByUser(int claimantId) throws DatabaseException {
        return claimDAO.getClaimsByUser(claimantId);
    }

    public void approveClaim(int claimId, int itemId, String remarks) throws DatabaseException {
        String note = (remarks == null || remarks.trim().isEmpty()) ? "Approved by Admin" : remarks.trim();
        claimDAO.updateClaimStatus(claimId, "APPROVED", note);
        itemDAO.updateItemStatus(itemId, "CLAIMED");
    }

    public void rejectClaim(int claimId, String remarks) throws DatabaseException {
        String note = (remarks == null || remarks.trim().isEmpty()) ? "Rejected by Admin" : remarks.trim();
        claimDAO.updateClaimStatus(claimId, "REJECTED", note);
    }
}
