package use_case.bucket_list;

import entities.Passport;

/** Passport storage used when reading or changing a user's saved dishes. */
public interface BucketListDataAccessInterface {
    /**
     * Retrieves the user's passport, starting with an empty passport for a new user.
     *
     * @param userId stable ID of the passport owner
     * @return the passport for the given user
     */
    Passport getPassport(String userId);

    /**
     * Stores the supplied passport under its owner's ID.
     *
     * @param passport passport whose stamps and saved dishes are used
     */
    void savePassport(Passport passport);
}
