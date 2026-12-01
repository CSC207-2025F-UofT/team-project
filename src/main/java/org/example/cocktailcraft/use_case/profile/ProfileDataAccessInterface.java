package org.example.cocktailcraft.use_case.profile;

import org.example.cocktailcraft.entity.User;

public interface ProfileDataAccessInterface {
    User get(String userId);
}
