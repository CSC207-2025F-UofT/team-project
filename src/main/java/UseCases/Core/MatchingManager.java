package UseCases.Core;


import UseCases.MatchingSystem.MatchingSystemInterface;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collection;

public class MatchingManager {
    private static MatchingManager instance;
    private final ArrayDeque<MatchedCandidate> candidates;
    private MatchingSystemInterface matchingSystemObject;

    public MatchingManager() {
        this.candidates = new ArrayDeque<>();
    }

    public static MatchingManager getInstance() {
        if (instance == null) {
            instance = new MatchingManager();
        }
        return instance;
    }

    private boolean refillCandidates() {
        UserContainer currentUserContainer = UseCaseManager.getInstance().getUserContainer();
        MatchedCandidate[] suggestions = matchingSystemObject.suggest(currentUserContainer);
        if (suggestions.length == 0) {
            return false;
        }
        candidates.addAll(Arrays.asList(suggestions));
        return true;
    }

    public MatchedCandidate peekCandidate() {
        if (candidates.isEmpty()) {
            if (!refillCandidates()) {
                // TODO handle empty candidates
            }
        }
        return candidates.peekFirst();
    }

    public MatchedCandidate pollCandidate() {
        if (candidates.isEmpty()) {
            if (!refillCandidates()) {
                // TODO handle empty candidates
            }
        }
        return candidates.pollFirst();
    }

    public void addCandidate(MatchedCandidate candidate) {
        candidates.add(candidate);
    }

    public void addCandidates(Collection<MatchedCandidate> candidates) {
        this.candidates.addAll(candidates);
    }

    public void clearCandidates() {
        candidates.clear();
    }

    public MatchingSystemInterface getMatchingSystemObject() {
        return matchingSystemObject;
    }

    public void setMatchingSystemObject(MatchingSystemInterface matchingSystemObject) {
        this.matchingSystemObject = matchingSystemObject;
    }
}
