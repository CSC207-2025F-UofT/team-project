package entity.deck;

import entity.Player;
import entity.card.*;

public class DeckFactory {
    public static Deck createDeck(Player owner) {
        Deck deck = new Deck();
        SpellCardFactory spellFactory = new SpellCardFactory();
        CharacterCardFactory charFactory = new CharacterCardFactory();
        SorceryCardFactory sorceryFactory = new SorceryCardFactory();

        // Add Characters
        addCopies(deck, charFactory, owner, "Aki", 1);
        addCopies(deck, charFactory, owner, "Archmage Aki", 1);
        addCopies(deck, charFactory, owner, "Astrus", 1);
        addCopies(deck, charFactory, owner, "Cadence", 1);
        addCopies(deck, charFactory, owner, "Cel", 1);
        addCopies(deck, charFactory, owner, "Chloe", 1);
        addCopies(deck, charFactory, owner, "Finn", 1);
        addCopies(deck, charFactory, owner, "Flaire", 1);
        addCopies(deck, charFactory, owner, "Goose", 1);
        addCopies(deck, charFactory, owner, "Kava", 1);
        addCopies(deck, charFactory, owner, "Kia", 1);
        addCopies(deck, charFactory, owner, "KiaGaming_UWU", 1);
        addCopies(deck, charFactory, owner, "Lost", 1);
        addCopies(deck, charFactory, owner, "Mel", 1);
        addCopies(deck, charFactory, owner, "Sarah", 1);
        addCopies(deck, charFactory, owner, "Seb", 1);
        addCopies(deck, charFactory, owner, "Starius", 1);

        // Add Spells
        addCopies(deck, spellFactory, owner, "Aurora", 2);
        addCopies(deck, spellFactory, owner, "Fireball", 2);
        addCopies(deck, spellFactory, owner, "Freeze", 2);
        addCopies(deck, spellFactory, owner, "Frost Arrow", 2);
        addCopies(deck, spellFactory, owner, "Heal", 3);
        addCopies(deck, spellFactory, owner, "Magic Blast", 3);
        addCopies(deck, spellFactory, owner, "Magic Missiles", 3);

        // Add Sorcery Cards
        addCopies(deck, sorceryFactory, owner, "Mirror", 5);
        addCopies(deck, sorceryFactory, owner, "Redirect", 5);
        addCopies(deck, sorceryFactory, owner, "Deflect", 5);

        deck.shuffle();

        return deck;
    }

    private static void addCopies(Deck deck, CardFactory cardFactory, Player owner, String name, int amount) {
        for (int i = 0; i < amount; i++) {
            Card card = cardFactory.create(owner, name);
            deck.addCard(card);
        }
    }
}
