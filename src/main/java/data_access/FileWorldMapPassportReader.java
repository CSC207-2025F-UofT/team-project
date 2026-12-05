package data_access;

import entities.Passport;
import entities.User;
import java.util.Optional;
import use_case.open_world_map.WorldMapPassportDataAccessInterface;
import use_case.open_world_map.WorldMapUserDataAccessInterface;
import use_case.open_world_map.WorldMapUserPassportDataAccessInterface;

/** Looks up the active account on each visit so the map follows login and logout. */
public final class FileWorldMapPassportReader implements WorldMapPassportDataAccessInterface {
    private final WorldMapUserDataAccessInterface users;
    private final WorldMapUserPassportDataAccessInterface passports;

    /**
     * Creates the reader.
     *
     * @param users looks up the signed-in account
     * @param passports loads that account's passport
     */
    public FileWorldMapPassportReader(
            WorldMapUserDataAccessInterface users,
            WorldMapUserPassportDataAccessInterface passports) {
        this.users = users;
        this.passports = passports;
    }

    @Override
    public Optional<Passport> getCurrentPassport() {
        String username = users.getCurrentUsername();
        User user = username == null ? null : users.get(username);
        if (user == null) {
            return Optional.empty();
        }
        return Optional.of(passports.getPassport(user.getUserId()));
    }
}
