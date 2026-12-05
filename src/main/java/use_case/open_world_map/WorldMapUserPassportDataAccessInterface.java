package use_case.open_world_map;

import entities.Passport;

/** Reads a passport by owner ID after the map has resolved the active account. */
public interface WorldMapUserPassportDataAccessInterface {
    /**
     * Loads a passport by its owner's ID.
     *
     * @param userId the passport owner's stable account ID
     * @return the owner's passport, initially empty for a new account
     */
    Passport getPassport(String userId);
}
