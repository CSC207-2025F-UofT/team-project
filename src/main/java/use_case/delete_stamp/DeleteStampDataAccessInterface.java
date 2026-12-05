package use_case.delete_stamp;

import entities.Passport;

/**
 * What the Delete Stamp use case needs from passport storage: loading and saving a passport.
 */
public interface DeleteStampDataAccessInterface {

    /**
     * Loads a user's passport.
     *
     * @param userId the user's ID
     * @return the user's passport (empty if they have none yet)
     */
    Passport getPassport(String userId);

    /**
     * Saves a user's passport.
     *
     * @param passport the passport to save
     */
    void savePassport(Passport passport);
}
