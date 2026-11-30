package use_case.practice_study_set;

import entity.Flashcard;
import entity.PracticeSession;
import entity.StudySet;
import use_case.cloud.CloudException;
import use_case.load_study_sets.LoadStudySetsDataAccessInterface;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The Interactor for the Practice Study Set use case (Use Case 7). It runs a
 * practice session: showing flashcards one at a time, recording whether the user
 * got each one, and summarising the results.
 */
public class PracticeStudySetInteractor implements PracticeStudySetInputBoundary {
  private final PracticeStudySetDataAccessInterface localStudySets;
  private final PracticeSessionDataAccessInterface sessions;
  private final LoadStudySetsDataAccessInterface database;
  private final PracticeStudySetOutputBoundary presenter;
  private final Random random;

  /**
   * Creates the interactor.
   *
   * @param localStudySets the locally cached study sets
   * @param sessions       stores the session in progress
   * @param database       loads study sets that are not cached yet
   * @param presenter      receives the results
   */
  public PracticeStudySetInteractor(PracticeStudySetDataAccessInterface localStudySets,
                                    PracticeSessionDataAccessInterface sessions,
                                    LoadStudySetsDataAccessInterface database,
                                    PracticeStudySetOutputBoundary presenter) {
    this(localStudySets, sessions, database, presenter, new Random());
  }

  /**
   * Creates the interactor with a given source of randomness for shuffling, so
   * that tests can make the shuffled order predictable.
   *
   * @param localStudySets the locally cached study sets
   * @param sessions       stores the session in progress
   * @param database       loads study sets that are not cached yet
   * @param presenter      receives the results
   * @param random         used to shuffle the flashcards
   */
  public PracticeStudySetInteractor(PracticeStudySetDataAccessInterface localStudySets,
                                    PracticeSessionDataAccessInterface sessions,
                                    LoadStudySetsDataAccessInterface database,
                                    PracticeStudySetOutputBoundary presenter,
                                    Random random) {
    this.localStudySets = localStudySets;
    this.sessions = sessions;
    this.database = database;
    this.presenter = presenter;
    this.random = random;
  }

  /**
   * Starts a session on the study set's flashcards, shuffled if asked to. The
   * study set's own order is never changed. Fails if the study set cannot be
   * loaded or has no flashcards.
   *
   * @param inputData the user, the study set to practice, and whether to shuffle
   */
  @Override
  public void start(PracticeStudySetInputData inputData) {
    final StudySet studySet;
    try {
      studySet = findOrLoad(inputData.getUserId(), inputData.getStudySetId());
    }
    catch (CloudException exception) {
      presenter.prepareFailView("Could not load this study set: " + exception.getMessage());
      return;
    }
    if (studySet == null) {
      presenter.prepareFailView("Could not find this study set. Please try again.");
      return;
    }
    if (studySet.getCardsList().isEmpty()) {                 // extension 2a
      presenter.prepareFailView("\"" + studySet.getName()
          + "\" has no flashcards yet. Add some in the Study sets tab first.");
      return;
    }

    final List<Flashcard> cards = new ArrayList<>(studySet.getCardsList().getCards());
    if (inputData.isShuffle()) {                             // extension 2b
      Collections.shuffle(cards, random);
    }
    startSession(new PracticeSession(studySet.getName(), cards));
  }

  /**
   * Records the result for the current flashcard, then shows the next flashcard,
   * or the summary if this was the last one.
   *
   * @param gotIt true for "Got it", false for "Still learning"
   */
  @Override
  public void markCurrent(boolean gotIt) {
    final PracticeSession session = currentSessionOrFail();
    if (session == null) {
      return;
    }
    session.markCurrent(gotIt);                              // step 6
    if (session.hasNext()) {
      session.next();
      presentCard(session);
    }
    else {
      presentSummary(session);                               // step 8
    }
  }

  /**
   * Shows the next flashcard without marking the current one.
   */
  @Override
  public void next() {
    final PracticeSession session = currentSessionOrFail();
    if (session != null) {
      session.next();
      presentCard(session);
    }
  }

  /**
   * Shows the previous flashcard.
   */
  @Override
  public void previous() {
    final PracticeSession session = currentSessionOrFail();
    if (session != null) {                                   // extension 6a
      session.previous();
      presentCard(session);
    }
  }

  /**
   * Ends the session and shows the summary so far.
   */
  @Override
  public void endSession() {
    final PracticeSession session = currentSessionOrFail();
    if (session != null) {                                   // extension 7a
      presentSummary(session);
    }
  }

  /**
   * Starts a new session with only the flashcards marked "Still learning". Fails
   * if no flashcards were marked "Still learning".
   */
  @Override
  public void practiceMissedCards() {
    final PracticeSession session = currentSessionOrFail();
    if (session == null) {
      return;
    }
    final List<Flashcard> missed = session.getStillLearningCards();
    if (missed.isEmpty()) {
      presenter.prepareFailView("No flashcards were marked \"Still learning\".");
      return;
    }
    startSession(new PracticeSession(session.getStudySetName(), missed));   // extension 8a
  }

  private void startSession(PracticeSession session) {
    sessions.saveCurrentSession(session);
    presentCard(session);
  }

  private PracticeSession currentSessionOrFail() {
    final PracticeSession session = sessions.getCurrentSession();
    if (session == null) {
      presenter.prepareFailView("No practice session is in progress. Choose a study set to review.");
    }
    return session;
  }

  private void presentCard(PracticeSession session) {
    final Flashcard card = session.getCurrentCard();
    presenter.prepareCardView(new PracticeStudySetOutputData(
        session.getStudySetName(), card.getQuestion(), card.getAnswer(),
        session.getCurrentIndex() + 1, session.size(), session.getCurrentResult(),
        session.hasPrevious(), session.hasNext()));
  }

  private void presentSummary(PracticeSession session) {
    presenter.prepareSummaryView(new PracticeSummaryOutputData(session.getStudySetName(),
        session.countGotIt(), session.countStillLearning(), session.size()));
  }

  /**
   * Returns the locally cached study set, first loading it from the database and
   * caching it if it is not cached yet.
   */
  private StudySet findOrLoad(String userId, String studySetId) throws CloudException {
    final StudySet cached = localStudySets.getStudySetById(studySetId);
    if (cached != null) {
      return cached;
    }
    localStudySets.install(userId, database.load(userId, studySetId));
    return localStudySets.getStudySetById(studySetId);
  }
}
