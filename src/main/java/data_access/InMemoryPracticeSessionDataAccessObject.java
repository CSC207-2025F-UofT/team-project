package data_access;

import entity.PracticeSession;
import use_case.practice_study_set.PracticeSessionDataAccessInterface;

/**
 * Keeps the practice session in progress in memory. Sessions are not saved
 * between runs of the app.
 */
public class InMemoryPracticeSessionDataAccessObject implements PracticeSessionDataAccessInterface {
  private PracticeSession currentSession;

  /**
   * Creates storage with no session in progress.
   */
  public InMemoryPracticeSessionDataAccessObject() { }

  /**
   * Returns the session in progress.
   *
   * @return the current practice session, or null if none has been started
   */
  @Override
  public PracticeSession getCurrentSession() { return currentSession; }

  /**
   * Stores a session as the one in progress, replacing any earlier session.
   *
   * @param session the practice session to store
   */
  @Override
  public void saveCurrentSession(PracticeSession session) { this.currentSession = session; }
}
