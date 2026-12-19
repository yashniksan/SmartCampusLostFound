package com.campus.lostfound.dao.impl;

import com.campus.lostfound.dao.ClaimDAO;
import com.campus.lostfound.exception.DatabaseException;
import com.campus.lostfound.model.Claim;
import com.campus.lostfound.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ClaimDAOImpl implements ClaimDAO {

    private static final String BASE_SELECT =
            "SELECT c.claim_id, c.item_id, i.item_name, i.item_type, c.claimant_id, "
                    + "u.full_name AS claimant_name, c.proof_description, c.claim_status, "
                    + "c.admin_remarks, c.claimed_at "
                    + "FROM claims c "
                    + "JOIN items i ON c.item_id = i.item_id "
                    + "JOIN users u ON c.claimant_id = u.user_id ";

    @Override
    public boolean submitClaim(Claim claim) throws DatabaseException {
        String sql = "INSERT INTO claims (item_id, claimant_id, proof_description, claim_status, admin_remarks) "
                + "VALUES (?, ?, ?, 'PENDING', 'Awaiting admin verification')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, claim.getItemId());
            ps.setInt(2, claim.getClaimantId());
            ps.setString(3, claim.getProofDescription());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error submitting claim: " + e.getMessage(), e);
        }
    }

    @Override
    public ArrayList<Claim> getAllClaims() throws DatabaseException {
        ArrayList<Claim> claims = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY c.claimed_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                claims.add(mapRowToClaim(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error loading claims: " + e.getMessage(), e);
        }
        return claims;
    }

    @Override
    public ArrayList<Claim> getClaimsByUser(int claimantId) throws DatabaseException {
        ArrayList<Claim> claims = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE c.claimant_id = ? ORDER BY c.claimed_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, claimantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    claims.add(mapRowToClaim(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error loading user's claims: " + e.getMessage(), e);
        }
        return claims;
    }

    @Override
    public boolean updateClaimStatus(int claimId, String status, String adminRemarks) throws DatabaseException {
        String sql = "UPDATE claims SET claim_status = ?, admin_remarks = ? WHERE claim_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, adminRemarks);
            ps.setInt(3, claimId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating claim status: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean hasPendingClaim(int itemId, int claimantId) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM claims WHERE item_id = ? AND claimant_id = ? AND claim_status = 'PENDING'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setInt(2, claimantId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error checking existing claim: " + e.getMessage(), e);
        }
        return false;
    }

    private Claim mapRowToClaim(ResultSet rs) throws SQLException {
        Claim claim = new Claim();
        claim.setClaimId(rs.getInt("claim_id"));
        claim.setItemId(rs.getInt("item_id"));
        claim.setItemName(rs.getString("item_name"));
        claim.setItemType(rs.getString("item_type"));
        claim.setClaimantId(rs.getInt("claimant_id"));
        claim.setClaimantName(rs.getString("claimant_name"));
        claim.setProofDescription(rs.getString("proof_description"));
        claim.setClaimStatus(rs.getString("claim_status"));
        claim.setAdminRemarks(rs.getString("admin_remarks"));
        claim.setClaimedAt(rs.getTimestamp("claimed_at"));
        return claim;
    }
}
