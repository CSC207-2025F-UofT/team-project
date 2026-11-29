package entity;

/** A quest's journal text and optional photo. */
public final class JournalEntry {
    private final String questId;
    private final String entry;
    private final byte[] photo;

    public JournalEntry(String questId, String entry, byte[] photo) {
        this.questId = questId;
        this.entry = entry;
        this.photo = photo == null ? null : photo.clone();
    }

    public String getQuestId() {
        return questId;
    }

    public String getEntry() {
        return entry;
    }

    public byte[] getPhoto() {
        return photo == null ? null : photo.clone();
    }
}
