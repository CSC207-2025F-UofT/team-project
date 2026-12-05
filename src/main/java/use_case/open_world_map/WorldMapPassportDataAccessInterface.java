package use_case.open_world_map;

import entities.Passport;

import java.util.Optional;

/** An empty optional means there is no signed-in account. A new account has an empty passport. */
public interface WorldMapPassportDataAccessInterface {
    Optional<Passport> getCurrentPassport();
}
