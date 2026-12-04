package UseCases.Core;

import java.util.HashSet;

/**
 * Data structure storing all matching system related information
 */
public class UserMatchingData {
    private final String username;
    private HashSet<String> seenOthers;
    private HashSet<String> collisions;
    private HashSet<String> outgoing;
    private HashSet<String> incoming;

    public UserMatchingData(String username) {
        this.username = username;
        this.seenOthers = new HashSet<>();
        this.collisions = new HashSet<>();
        this.outgoing = new HashSet<>();
        this.incoming = new HashSet<>();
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

    public HashSet<String> getCollisions() {
        return collisions;
    }

    public void setCollisions(HashSet<String> collisions) {
        this.collisions = collisions;
    }

    public HashSet<String> getOutgoing() {
        return outgoing;
    }

    public void setOutgoing(HashSet<String> outgoing) {
        this.outgoing = outgoing;
    }

    public HashSet<String> getIncoming() {
        return incoming;
    }

    public void setIncoming(HashSet<String> incoming) {
        this.incoming = incoming;
    }
}
