package interface_adapter.list_marked_pets;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * What the screens know about the signed-in adopter's marked cats.
 */
public class MarkedState {
    private List<MarkedCardData> cards = new ArrayList<>();
    private Set<String> markedIds = new LinkedHashSet<>();
    private boolean needsLogin;
    private String message = "";

    /**
     * Returns the cards on the Marked page.
     *
     * @return the cards, empty if none
     */
    public List<MarkedCardData> getCards() {
        return cards;
    }

    /**
     * Sets the cards on the Marked page.
     *
     * @param cards the cards
     */
    public void setCards(List<MarkedCardData> cards) {
        this.cards = cards;
    }

    /**
     * Returns the ids of every marked cat, used to show which Mark buttons are on.
     *
     * @return the pet ids
     */
    public Set<String> getMarkedIds() {
        return markedIds;
    }

    /**
     * Sets the ids of every marked cat.
     *
     * @param markedIds the pet ids
     */
    public void setMarkedIds(Set<String> markedIds) {
        this.markedIds = markedIds;
    }

    /**
     * Tells whether the visitor must log in to mark cats.
     *
     * @return true if nobody is logged in
     */
    public boolean isNeedsLogin() {
        return needsLogin;
    }

    /**
     * Sets whether the visitor must log in.
     *
     * @param needsLogin true if nobody is logged in
     */
    public void setNeedsLogin(boolean needsLogin) {
        this.needsLogin = needsLogin;
    }

    /**
     * Returns the sentence shown when there is nothing to list.
     *
     * @return the message, empty when there are cards
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the sentence shown when there is nothing to list.
     *
     * @param message the message
     */
    public void setMessage(String message) {
        this.message = message;
    }
}
