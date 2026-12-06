package entity;

import java.util.Collection;
import java.util.Map;

/** Simple factory: the single place outside this package where users are created. */
public final class UserFactory {
    /**
     * Creates a brand-new user with an empty "Saved" outfit.
     *
     * @param username the user's username
     * @param password the user's password
     * @return the new user
     */
    public User register(String username, String password) {
        return new User(username, password, Map.of());
    }

    /**
     * Rebuilds a user from stored data.
     *
     * @param username the stored username
     * @param password the stored password
     * @param outfits a map from outfit name to the products in that outfit; it is copied
     * @return the rebuilt user
     */
    public User reconstitute(String username, String password,
                             Map<String, ? extends Collection<Product>> outfits) {
        return new User(username, password, outfits);
    }
}
