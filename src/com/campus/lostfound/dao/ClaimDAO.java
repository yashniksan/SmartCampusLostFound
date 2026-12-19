package com.campus.lostfound.dao;

import com.campus.lostfound.exception.DatabaseException;
import com.campus.lostfound.model.Claim;

import java.util.ArrayList;

public interface ClaimDAO {
    boolean submitClaim(Claim claim) throws DatabaseException;

    ArrayList<Claim> getAllClaims() throws DatabaseException;

    ArrayList<Claim> getClaimsByUser(int claimantId) throws DatabaseException;

    boolean updateClaimStatus(int claimId, String status, String adminRemarks) throws DatabaseException;

    boolean hasPendingClaim(int itemId, int claimantId) throws DatabaseException;
}
