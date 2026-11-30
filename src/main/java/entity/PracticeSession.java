package entity;

import java.util.ArrayList;
import java.util.List;

/**
 * One practice session on a study set's flashcards: which flashcard is current,
 * and which flashcards the user has marked "Got it" or "Still learning".
 */
public class PracticeSession {
  private final String studySetName;
  private final List<Flashcard> cards;
  private final Boolean[] results;      // null = not marked, true = got it, false = still learning
  private int currentIndex = 0;

  /**
   * Starts a session on the first flashcard, with nothing marked yet.
   *
   * @param studySetName the name of the study set being practised
   * @param cards        the flashcards to practise, in the order to show them; at least one
   * @throws IllegalArgumentException if there are no flashcards
   */
  public PracticeSession(String studySetName, List<Flashcard> cards) {
    if (cards.isEmpty()) {
      throw new IllegalArgumentException("A practice session needs at least one flashcard.");
    }
    this.studySetName = studySetName;
    this.cards = List.copyOf(cards);
    this.results = new Boolean[cards.size()];
  }

  /**
   * Returns the study set's name.
   *
   * @return the name of the study set being practised
   */
  public String getStudySetName() { return studySetName; }

  /**
   * Returns the flashcard being shown.
   *
   * @return the current flashcard
   */
  public Flashcard getCurrentCard() { return cards.get(currentIndex); }

  /**
   * Returns the current flashcard's position.
   *
   * @return the position of the current flashcard, starting at 0
   */
  public int getCurrentIndex() { return currentIndex; }

  /**
   * Returns the number of flashcards in the session.
   *
   * @return how many flashcards are being practised
   */
  public int size() { return cards.size(); }

  /**
   * Returns how the current flashcard was marked.
   *
   * @return true for "Got it", false for "Still learning", or null if not marked yet
   */
  public Boolean getCurrentResult() { return results[currentIndex]; }

  /**
   * Checks whether there is a flashcard after the current one.
   *
   * @return true if the current flashcard is not the last one
   */
  public boolean hasNext() { return currentIndex < cards.size() - 1; }

  /**
   * Checks whether there is a flashcard before the current one.
   *
   * @return true if the current flashcard is not the first one
   */
  public boolean hasPrevious() { return currentIndex > 0; }

  /**
   * Moves to the next flashcard. Does nothing on the last flashcard.
   */
  public void next() {
    if (hasNext()) {
      currentIndex++;
    }
  }

  /**
   * Moves to the previous flashcard. Does nothing on the first flashcard.
   */
  public void previous() {
    if (hasPrevious()) {
      currentIndex--;
    }
  }

  /**
   * Records how the user did on the current flashcard, replacing any earlier mark.
   *
   * @param gotIt true for "Got it", false for "Still learning"
   */
  public void markCurrent(boolean gotIt) { results[currentIndex] = gotIt; }

  /**
   * Counts the flashcards marked "Got it".
   *
   * @return how many flashcards were marked "Got it"
   */
  public int countGotIt() { return count(Boolean.TRUE); }

  /**
   * Counts the flashcards marked "Still learning".
   *
   * @return how many flashcards were marked "Still learning"
   */
  public int countStillLearning() { return count(Boolean.FALSE); }

  /**
   * Returns the flashcards marked "Still learning", in session order.
   *
   * @return the flashcards the user still needs to practise
   */
  public List<Flashcard> getStillLearningCards() {
    final List<Flashcard> missed = new ArrayList<>();
    for (int i = 0; i < cards.size(); i++) {
      if (Boolean.FALSE.equals(results[i])) {
        missed.add(cards.get(i));
      }
    }
    return missed;
  }

  private int count(Boolean result) {
    int count = 0;
    for (Boolean r : results) {
      if (result.equals(r)) {
        count++;
      }
    }
    return count;
  }
}
