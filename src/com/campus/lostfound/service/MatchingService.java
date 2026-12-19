package com.campus.lostfound.service;

import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.dao.impl.ItemDAOImpl;
import com.campus.lostfound.exception.DatabaseException;
import com.campus.lostfound.model.FoundItem;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.LostItem;
import com.campus.lostfound.model.MatchResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Compares Lost and Found items to suggest potential matches based on category,
 * item name keywords, and campus location.
 */
public class MatchingService {
    private final ItemDAO itemDAO;

    public MatchingService() {
        this.itemDAO = new ItemDAOImpl();
    }

    public ArrayList<MatchResult> findPossibleMatches() throws DatabaseException {
        ArrayList<Item> lostList = itemDAO.getItemsByType("LOST");
        ArrayList<Item> foundList = itemDAO.getItemsByType("FOUND");
        ArrayList<MatchResult> matches = new ArrayList<>();

        for (Item l : lostList) {
            if ("CLAIMED".equalsIgnoreCase(l.getStatus()) || "CLOSED".equalsIgnoreCase(l.getStatus())) {
                continue;
            }
            LostItem lost = (LostItem) l;
            for (Item f : foundList) {
                if ("CLAIMED".equalsIgnoreCase(f.getStatus()) || "CLOSED".equalsIgnoreCase(f.getStatus())) {
                    continue;
                }
                FoundItem found = (FoundItem) f;
                MatchResult result = evaluateMatch(lost, found);
                if (result != null) {
                    matches.add(result);
                }
            }
        }

        matches.sort((a, b) -> Integer.compare(b.getMatchScore(), a.getMatchScore()));
        return matches;
    }

    private MatchResult evaluateMatch(LostItem lost, FoundItem found) {
        int score = 0;
        ArrayList<String> reasons = new ArrayList<>();

        if (lost.getCategory().equalsIgnoreCase(found.getCategory())) {
            score += 40;
            reasons.add("Same category");
        }

        Set<String> lostWords = tokenize(lost.getItemName() + " " + lost.getDescription());
        Set<String> foundWords = tokenize(found.getItemName() + " " + found.getDescription());
        int commonWords = countOverlap(lostWords, foundWords);
        if (commonWords > 0) {
            int wordPoints = Math.min(40, commonWords * 15);
            score += wordPoints;
            reasons.add(commonWords + " matching keyword(s)");
        }

        Set<String> lostLoc = tokenize(lost.getLocation());
        Set<String> foundLoc = tokenize(found.getLocation());
        if (countOverlap(lostLoc, foundLoc) > 0) {
            score += 20;
            reasons.add("Nearby location");
        }

        if (score >= 50) {
            return new MatchResult(lost, found, Math.min(100, score), String.join(", ", reasons));
        }
        return null;
    }

    private Set<String> tokenize(String text) {
        Set<String> tokens = new HashSet<>();
        if (text == null) {
            return tokens;
        }
        String cleaned = text.toLowerCase().replaceAll("[^a-z0-9\\s]", " ");
        for (String word : Arrays.asList(cleaned.split("\\s+"))) {
            if (word.length() >= 3) {
                tokens.add(word);
            }
        }
        return tokens;
    }

    private int countOverlap(Set<String> a, Set<String> b) {
        int count = 0;
        for (String word : a) {
            if (b.contains(word)) {
                count++;
            }
        }
        return count;
    }
}
