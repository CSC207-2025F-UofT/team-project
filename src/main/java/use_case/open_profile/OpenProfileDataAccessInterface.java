package use_case.open_profile;

import entities.Passport;

/** The passport data access method the Open Profile use case needs. */
public interface OpenProfileDataAccessInterface {

    /**
     * Returns the passport of the given user (empty if they have no stamps yet).
     *
     * @param userId the user's ID
     * @return the user's passport
     */
    Passport getPassport(String userId);
}
