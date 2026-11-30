package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The flashcards section of a {@link StudySet}.
 */
public class CardsList implements EditTimeline {
  private final List<Flashcard> cards = new ArrayList<>();

  private final MementoHistory<List<Flashcard>> history = new MementoHistory<>();

  /**
   * Creates an empty cards list.
   */
  public CardsList() { }

  /** Rehydrates a working copy with an empty local edit history. */
  public CardsList(List<Flashcard> initialCards) { cards.addAll(initialCards); }

  public long undoOrder() { return history.undoOrder(); }
  public long redoOrder() { return history.redoOrder(); }
  public long lastEdit() { return history.lastEdit(); }

  public boolean canUndo() { return history.canUndo(); }
  public boolean canRedo() { return history.canRedo(); }

  public void undo() {
    if (canUndo()) { restore(history.undo(List.copyOf(cards))); }
  }

  public void redo() {
    if (canRedo()) { restore(history.redo(List.copyOf(cards))); }
  }

  private void restore(List<Flashcard> snapshot) {
    cards.clear();
    cards.addAll(snapshot);
  }

  private void checkpoint() { history.record(List.copyOf(cards)); }

  /**
   * Adds a flashcard to the end of the list.
   *
   * @param card the flashcard to add
   */
  public void addCard(Flashcard card) { checkpoint(); cards.add(card); }

  /**
   * Removes a flashcard from the list, if present.
   *
   * @param card the flashcard to remove
   */
  public void removeCard(Flashcard card) {
    if (cards.contains(card)) {
      checkpoint();
      cards.remove(card);
    }
  }

  /**
   * Replaces a flashcard's text, keeping its identity and place in the list.
   *
   * @param index the position of the flashcard to replace, starting at 0
   * @param card  the flashcard to put in its place
   * @throws IndexOutOfBoundsException if there is no flashcard at that position
   */
  public void replaceCard(int index, Flashcard card) {
    final Flashcard previous = cards.get(index);
    if (java.util.Objects.equals(previous.getQuestion(), card.getQuestion())
        && java.util.Objects.equals(previous.getAnswer(), card.getAnswer())) { return; }
    final String id = previous.getId();
    checkpoint();
    cards.set(index, new Flashcard(id, card.getQuestion(), card.getAnswer()));
  }

  /**
   * Moves a flashcard to a new position. The flashcards in between shift by one
   * place to make room.
   *
   * @param fromIndex the current position of the flashcard, starting at 0
   * @param toIndex   the position to move it to, starting at 0
   * @throws IndexOutOfBoundsException if either position is outside the list
   */
  public void moveCard(int fromIndex, int toIndex) {
    java.util.Objects.checkIndex(fromIndex, cards.size());
    java.util.Objects.checkIndex(toIndex, cards.size());
    if (fromIndex == toIndex) { return; }
    checkpoint();
    cards.add(toIndex, cards.remove(fromIndex));
  }

  /**
   * Returns the flashcards in this list.
   *
   * @return an unmodifiable view of the flashcards
   */
  public List<Flashcard> getCards() { return Collections.unmodifiableList(cards); }

  /**
   * Returns the number of flashcards.
   *
   * @return the number of flashcards in the list
   */
  public int size() { return cards.size(); }

  /**
   * Checks whether the list has no flashcards.
   *
   * @return true if the list is empty
   */
  public boolean isEmpty() { return cards.isEmpty(); }
}