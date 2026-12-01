package usecase.playcard;

/** Immutable description of a completed play. The name is display data, never card identity. */
public record PlayCardOutputData(int handIndex, int destinationX, int destinationY, String cardName,
                                 boolean spellEquipment) {
    /** Existing Character placement callers remain source compatible. */
    public PlayCardOutputData(int handIndex, int destinationX, int destinationY, String cardName) {
        this(handIndex, destinationX, destinationY, cardName, false);
    }
}
