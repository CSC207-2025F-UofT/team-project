package DataAccess;

import Entities.UserProfile;
import java.sql.SQLException;
import java.util.Optional;

public interface UserProfileDataAccessInterface {
    void create(String username, UserProfile profile) throws SQLException;

    void update(String username, UserProfile profile) throws SQLException;

    Optional<UserProfile> findByUsername(String username) throws SQLException;

    boolean deleteByUsername(String username) throws SQLException;
}
