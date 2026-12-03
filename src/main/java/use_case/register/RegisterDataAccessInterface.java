
package use_case.register;

import entity.User;

public interface RegisterDataAccessInterface {
    boolean existsByName(String username);

    void save(User user);
}
