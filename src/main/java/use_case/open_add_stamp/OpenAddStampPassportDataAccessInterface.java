package use_case.open_add_stamp;

import entities.Passport;

/** The passport data the Open Add Stamp use case needs: it only ever reads. */
public interface OpenAddStampPassportDataAccessInterface {

    /**
     * Returns the passport for the given user.
     *
     * @param userId the user whose passport to load
     * @return their passport, or a new empty passport if they have none yet
     */
    Passport getPassport(String userId);
}
