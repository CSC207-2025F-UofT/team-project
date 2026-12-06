package use_case.review_application;

import entity.ApplicationStatus;

/**
 * Defines the data access operations required to review applications.
 */
public interface ReviewApplicationDataAccessInterface {

    /**
     * Updates the status only if the application is currently pending.
     *
     * @return true if the status was successfully updated
     */
    boolean updatePendingStatus(
            String applicationID, ApplicationStatus decision);
}