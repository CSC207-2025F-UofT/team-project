package use_case.practice_study_set;

import entity.Flashcard;
import entity.StudySet;
import use_case.cloud.CloudException;
import use_case.load_study_sets.LoadStudySetsDataAccessInterface;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The Interactor for the Practice Study Set use case (Use Case 7). It starts a
 * session on the study set's flashcards, in their saved order or shuffled. If
 * the study set is not cached locally yet, it is loaded from the database first.
 */
public class PracticeStudySetInteractor implements PracticeStudySetInputBoundary {
  private final PracticeStudySetDataAccessInterface localStudySets;
  private final LoadStudySetsDataAccessInterface database;
  private final PracticeStudySetOutputBoundary presenter;
  private final Random random;

  /**
   * Creates the interactor.
   *
   * @param localStudySets the locally cached study sets
   * @param database       loads study sets that are not cached yet
   * @param presenter      receives the success or failure result
   */
  public PracticeStudySetInteractor(PracticeStudySetDataAccessInterface localStudySets,
                                    LoadStudySetsDataAccessInterface database,
                                    PracticeStudySetOutputBoundary presenter) {
    this(localStudySets, database, presenter, new Random());
  }

  /**
   * Creates the interactor with a given source of randomness for shuffling, so
   * that tests can make the shuffled order predictable.
   *
   * @param localStudySets the locally cached study sets
   * @param database       loads study sets that are not cached yet
   * @param presenter      receives the success or failure result
   * @param random         used to shuffle the flashcards
   */
  public PracticeStudySetInteractor(PracticeStudySetDataAccessInterface localStudySets,
                                    LoadStudySetsDataAccessInterface database,
                                    PracticeStudySetOutputBoundary presenter,
                                    Random random) {
    this.localStudySets = localStudySets;
    this.database = database;
    this.presenter = presenter;
    this.random = random;
  }

  /**
   * Starts a practice session on the study set's flashcards, shuffling them first
   * if asked to. The study set's own order is never changed. Fails if the study
   * set cannot be loaded or has no flashcards.
   *
   * @param inputData the user, the study set to practice, and whether to shuffle
   */
  @Override
  public void execute(PracticeStudySetInputData inputData) {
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

    final List<PracticeStudySetOutputData.Card> cards = new ArrayList<>();
    for (Flashcard flashcard : studySet.getCardsList().getCards()) {
      cards.add(new PracticeStudySetOutputData.Card(flashcard.getQuestion(), flashcard.getAnswer()));
    }
    if (inputData.isShuffle()) {                             // extension 2b
      Collections.shuffle(cards, random);
    }
    presenter.prepareSuccessView(new PracticeStudySetOutputData(studySet.getName(), cards));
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
