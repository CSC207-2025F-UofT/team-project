package use_case.export_stats;

import entities.Passport;

/** The passport data access method the Export Stats use case needs. */
public interface ExportStatsPassportDataAccessInterface {

    /**
     * Returns the passport of the given user (empty if they have no stamps yet).
     *
     * @param userId the user's ID
     * @return the user's passport
     */
    Passport getPassport(String userId);
}
