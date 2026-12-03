package use_case.access_deck;

import entity.Deck;

import java.util.List;

public interface AccessDeckDataAccessInterface {
    /** The private decks whose permission is exactly this text. */
    List<Deck> findDecksByPermission(String permission);

    /** Gives the user access to the deck (they can open and study it, but not edit it). */
    void addMember(int deckId, String username);
}
