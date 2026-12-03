package UseCases.Core;

import java.util.HashSet;

/**
 * Data structure storing all matching system related information
 */
public class UserMatchingData {
    private final String username;
    private HashSet<String> seenOthers;

    public UserMatchingData(String username) {
        this.username = username;
        this.seenOthers = new HashSet<>();
    }

    public String getUsername() {
        return username;
    }

    public HashSet<String> getSeenOthers() {
        return seenOthers;
    }

    public void setSeenOthers(HashSet<String> seenOthers) {
        this.seenOthers = seenOthers;
    }

    public void addSeenOthers(String seenUsername) {
        seenOthers.add(seenUsername);
    }
}
