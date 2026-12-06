package interface_adapter.browse_pets;

import java.util.List;

/**
 * What the gallery screen shows: the cards for the cats that match the filters.
 */
public class GalleryState {
    private List<PetCardData> cards = List.of();
    private String emptyMessage = "";

    /**
     * Returns the cards to show.
     *
     * @return the cards, empty if no pet matched
     */
    public List<PetCardData> getCards() {
        return cards;
    }

    /**
     * Replaces the cards.
     *
     * @param cards the new cards
     */
    public void setCards(List<PetCardData> cards) {
        this.cards = List.copyOf(cards);
    }

    /**
     * Returns what to tell the visitor when there are no cards: either that no cat is available at all, or that
     * no cat matches the filters.
     *
     * @return the message, empty if there are cards
     */
    public String getEmptyMessage() {
        return emptyMessage;
    }

    /**
     * Sets what to tell the visitor when there are no cards.
     *
     * @param emptyMessage the message
     */
    public void setEmptyMessage(String emptyMessage) {
        this.emptyMessage = emptyMessage;
    }
}
