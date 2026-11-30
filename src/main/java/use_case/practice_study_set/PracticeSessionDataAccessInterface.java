package use_case.practice_study_set;

import entity.PracticeSession;

/**
 * Stores the practice session that is in progress, so each step of the use case
 * (mark, next, previous, end) works on the same session.
 */
public interface PracticeSessionDataAccessInterface {
  /**
   * Returns the session in progress.
   *
   * @return the current practice session, or null if none has been started
   */
  PracticeSession getCurrentSession();

  /**
   * Stores a session as the one in progress, replacing any earlier session.
   *
   * @param session the practice session to store
   */
  void saveCurrentSession(PracticeSession session);
}
