package com.campus.lostfound.model;

/**
 * Holds a potential match between a LostItem and a FoundItem with a similarity score.
 */
public class MatchResult {
    private final LostItem lostItem;
    private final FoundItem foundItem;
    private final int matchScore;
    private final String matchReason;

    public MatchResult(LostItem lostItem, FoundItem foundItem, int matchScore, String matchReason) {
        this.lostItem = lostItem;
        this.foundItem = foundItem;
        this.matchScore = matchScore;
        this.matchReason = matchReason;
    }

    public LostItem getLostItem() {
        return lostItem;
    }

    public FoundItem getFoundItem() {
        return foundItem;
    }

    public int getMatchScore() {
        return matchScore;
    }

    public String getMatchReason() {
        return matchReason;
    }
}
