package use_case.practice_study_set;

import entity.StudySet;
import use_case.cloud.CloudException;
import use_case.cloud.SetSnapshot;

/**
 * The local storage operations the Practice Study Set use case needs: finding a
 * study set that is already cached, and caching one loaded from the database.
 */
public interface PracticeStudySetDataAccessInterface {
  /**
   * Finds a locally cached study set by its id.
   *
   * @param studySetId the id of the study set
   * @return the study set, or null if it is not cached locally
   */
  StudySet getStudySetById(String studySetId);

  /**
   * Caches a study set loaded from the database, so later lookups find it locally.
   *
   * @param userId   the id of the user who owns the study set
   * @param snapshot the study set as loaded from the database
   * @throws CloudException if the study set cannot be cached
   */
  void install(String userId, SetSnapshot snapshot) throws CloudException;
}
