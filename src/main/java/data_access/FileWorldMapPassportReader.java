package data_access;

import entities.Passport;
import entities.User;
import use_case.open_add_stamp.OpenAddStampPassportDataAccessInterface;
import use_case.open_add_stamp.OpenAddStampUserDataAccessInterface;
import use_case.open_world_map.WorldMapPassportDataAccessInterface;

import java.util.Optional;

/** Looks up the active account on each visit so the map follows login and logout. */
public final class FileWorldMapPassportReader implements WorldMapPassportDataAccessInterface {
    private final OpenAddStampUserDataAccessInterface users;
    private final OpenAddStampPassportDataAccessInterface passports;

    public FileWorldMapPassportReader(OpenAddStampUserDataAccessInterface users,
                                      OpenAddStampPassportDataAccessInterface passports) {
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
