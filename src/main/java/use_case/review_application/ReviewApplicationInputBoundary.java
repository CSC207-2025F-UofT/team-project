package use_case.review_application;

import entity.ApplicationStatus;

/**
 * Defines the use case for approving or rejecting an application.
 */
public interface ReviewApplicationInputBoundary {

    void execute(String applicationID, ApplicationStatus decision);
}