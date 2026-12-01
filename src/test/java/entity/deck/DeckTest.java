package entity.deck;

import entity.Player;
import entity.card.Card;
import entity.card.CharacterCard;
import entity.card.SorceryCard;
import entity.card.SpellCard;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.EmptyStackException;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeckTest {
    private final Deck deck = new Deck();
    private final Player player = new Player("Player 1");

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2})
    void selectedRemovalPreservesOrderAndIdentityOfEveryRemainingCard(int selectedIndex) {
        List<Card> original = List.of(new CharacterCard(player, "Aki", 200, 3),
                new SpellCard(player, "Fireball"), new CharacterCard(player, "Kia", 200, 3));
        original.forEach(deck::addCard);
        Card selected = original.get(selectedIndex);
        List<Card> expected = new ArrayList<>(original);
        expected.remove(selectedIndex);

        assertTrue(deck.removeCard(selected));

        assertFalse(deck.containsCard(selected));
        assertEquals(expected.size(), deck.size());
        for (int index = 0; index < expected.size(); index++) {
            assertSame(expected.get(index), deck.getCards().get(index));
        }
    }

    @Test
    void duplicateNamesAndOverriddenEqualityDoNotReplaceInstanceIdentity() {
        Card first = new NameEqualCard(player, "Duplicate");
        Card second = new NameEqualCard(player, "Duplicate");
        Card outsider = new NameEqualCard(player, "Duplicate");
        deck.addCard(first);
        deck.addCard(second);
        assertEquals(first, second);
        assertTrue(deck.containsCard(second));
        assertFalse(deck.containsCard(outsider));
        assertFalse(deck.removeCard(outsider));

        assertTrue(deck.removeCard(second));

        assertEquals(1, deck.size());
        assertSame(first, deck.getCards().getFirst());
        assertTrue(deck.containsCard(first));
        assertFalse(deck.containsCard(second));
    }

    @Test
    void missingOrNullSelectionCannotChangeDeck() {
        Card card = new CharacterCard(player, "Aki", 200, 3);
        deck.addCard(card);
        assertFalse(deck.containsCard(null));
        assertFalse(deck.removeCard(null));
        assertFalse(deck.removeCard(new CharacterCard(player, "Aki", 200, 3)));
        assertEquals(1, deck.size());
        assertSame(card, deck.getCards().getFirst());
    }

    @Test
    void anInstanceCanOnlyBeRemovedOnce() {
        Card card = new CharacterCard(player, "Aki", 200, 3);
        deck.addCard(card);
        assertTrue(deck.removeCard(card));
        assertFalse(deck.removeCard(card));
        assertTrue(deck.isEmpty());
    }

    private static class NameEqualCard extends Card {
        NameEqualCard(Player owner, String name) { super(owner, name); }

        @Override
        public boolean equals(Object other) {
            return other instanceof NameEqualCard card && getName().equals(card.getName());
        }

        @Override
        public int hashCode() { return getName().hashCode(); }
    }

    @Test
    void cardSnapshotIsReadOnlyAndDoesNotRemoveOrCopyCards() {
        Card character = new CharacterCard(player, "Aki", 200, 3);
        deck.addCard(character);
        var cards = deck.getCards();
        assertSame(character, cards.getFirst());
        assertThrows(UnsupportedOperationException.class, cards::clear);
        assertSame(character, deck.drawCard());
        assertEquals(1, cards.size());
        assertTrue(deck.isEmpty());
    }

    @Test
    void cardSnapshotIsReadOnlyAndDoesNotRemoveOrCopyCards() {
        Card character = new CharacterCard(player, "Aki", 200, 3);
        deck.addCard(character);
        var cards = deck.getCards();
        assertSame(character, cards.getFirst());
        assertThrows(UnsupportedOperationException.class, cards::clear);
        assertSame(character, deck.drawCard());
        assertEquals(1, cards.size());
        assertTrue(deck.isEmpty());
    }

    @Test
    void drawsTheMostRecentlyAddedCardFirst() {
        Card character = new CharacterCard(player, "Aki", 200, 3);
        Card spell = new SpellCard(player, "Fireball");
        deck.addCard(character);
        deck.addCard(spell);

        assertSame(spell, deck.drawCard());
        assertSame(character, deck.drawCard());
        assertThrows(EmptyStackException.class, deck::drawCard);
    }

    @Test
    void shufflePreservesTheCards() {
        Card character = new CharacterCard(player, "Kia", 200, 3);
        Card spell = new SpellCard(player, "Magic Missiles");
        Card sorcery = new SorceryCard(player, "Mirror", true);
        deck.addCard(character);
        deck.addCard(spell);
        deck.addCard(sorcery);

        deck.shuffle();

        assertEquals(Set.of(character, spell, sorcery), Set.of(deck.drawCard(), deck.drawCard(), deck.drawCard()));
        assertThrows(EmptyStackException.class, deck::drawCard);
    }
}
