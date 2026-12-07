package entity;

/**
 * A registered walker.
 * The username is unique, so we also use it as the user's id.
 * We only ever store a hash of the password, never the password itself.
 */
public record User(String username, String passwordHash) {
}
