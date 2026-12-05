package data_access;

import entities.Passport;
import entities.User;
import use_case.open_world_map.WorldMapPassportDataAccessInterface;

import java.util.Optional;

/** Looks up the active account on each visit so the map follows login and logout. */
public final class FileWorldMapPassportReader implements WorldMapPassportDataAccessInterface {
    private final FileUserDataAccessObject users;
    private final FilePassportDataAccessObject passports;

    public FileWorldMapPassportReader(FileUserDataAccessObject users, FilePassportDataAccessObject passports) {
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
