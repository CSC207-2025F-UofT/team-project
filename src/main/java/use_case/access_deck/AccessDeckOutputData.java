package use_case.access_deck;

public class AccessDeckOutputData {
    private final int deckId;
    private final String deckName;
    private final boolean alreadyHadAccess;

    public AccessDeckOutputData(int deckId, String deckName, boolean alreadyHadAccess) {
        this.deckId = deckId;
        this.deckName = deckName;
        this.alreadyHadAccess = alreadyHadAccess;
    }

    public int getDeckId() {
        return deckId;
    }

    public String getDeckName() {
        return deckName;
    }

    public boolean hadAccessBefore() {
        return alreadyHadAccess;
    }
}
