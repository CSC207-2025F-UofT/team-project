package org.example.cocktailcraft.use_case.profile;

import java.util.List;

public class ProfileOutputData {

    private final String username;
    private final List<String> favouriteNames;
    private final List<String> customRecipeNames;

    public ProfileOutputData(String username,
                             List<String> favouriteNames,
                             List<String> customRecipeNames) {
        this.username = username;
        this.favouriteNames = List.copyOf(favouriteNames);
        this.customRecipeNames = List.copyOf(customRecipeNames);
    }

    public String getUsername() {
        return username;
    }

    public List<String> getFavouriteNames() {
        return favouriteNames;
    }

    public List<String> getCustomRecipeNames() {
        return customRecipeNames;
    }
}
