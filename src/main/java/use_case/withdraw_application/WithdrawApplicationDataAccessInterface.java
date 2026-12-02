package use_case.withdraw_application;

import entity.Application;

/**
 * The data access the Withdraw Application Use Case needs.
 */
public interface WithdrawApplicationDataAccessInterface {

    /**
     * Returns the application with the given id.
     * @param applicationId the application's id
     * @return the application, or null if there is none
     */
    Application getApplicationById(String applicationId);

    /**
     * Saves the application, replacing the older copy.
     * @param application the application to save
     */
    void save(Application application);
}
