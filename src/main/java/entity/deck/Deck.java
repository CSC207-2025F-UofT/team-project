package entity.deck;

import entity.card.Card;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Stack;

public class Deck {
    private Stack<Card> deck;
    private Random random = new Random();

    public Deck() {
        this.deck = new Stack<>();
    }

    public void shuffle(){
        Collections.shuffle(this.deck, this.random);
    }

    public void addCard(Card card){
        this.deck.push(card);
    }

    public Card drawCard(){
        return this.deck.pop();
    }

    public boolean isEmpty() { return this.deck.isEmpty(); }

    public int size()        { return this.deck.size(); }

    /** Read-only snapshot retaining the canonical card instances. */
    public List<Card> getCards() { return List.copyOf(deck); }

    /** Membership by reference, not by name or a card subclass's equality implementation. */
    public boolean containsCard(Card card) {
        return card != null && deck.stream().anyMatch(existing -> existing == card);
    }

    /** Removes one exact instance, retaining the order and identity of all other entries. */
    public boolean removeCard(Card card) {
        if (card == null) {
            return false;
        }
        for (int index = 0; index < deck.size(); index++) {
            if (deck.get(index) == card) {
                deck.remove(index);
                return true;
            }
        }
        return false;
    }
}
