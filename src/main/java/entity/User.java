package entity;

/**
 * A registered account. The credential is an encoded hash, never a raw password.
 */
public final class User {
    private final String name;
    private final String passwordHash;

    public User(String name, String passwordHash) {
        if (name == null || name.isBlank() || passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("An account needs a name and a password hash.");
        }
        this.name = name;
        this.passwordHash = passwordHash;
    }

    public String getName() {
        return name;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}
