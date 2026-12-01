package org.example.cocktailcraft.use_case.profile;

import java.io.IOException;
import java.util.List;

import org.example.cocktailcraft.entity.CustomRecipe;


public interface ProfileRecipeDataAccessInterface {
    List<CustomRecipe> findByOwnerId(String ownerId)
            throws IOException;
}
