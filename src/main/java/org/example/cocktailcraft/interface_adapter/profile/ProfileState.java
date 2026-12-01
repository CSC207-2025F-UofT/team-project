package org.example.cocktailcraft.interface_adapter.profile;

import java.util.List;

public class ProfileState {

    private String username = "";
    private List<String> favouriteNames = List.of();
    private List<String> customRecipeNames = List.of();
    private String errorMessage = "";
    private boolean profileSuccessful;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<String> getFavouriteNames() {
        return favouriteNames;
    }

    public void setFavouriteNames(List<String> favouriteNames) {
        this.favouriteNames = List.copyOf(favouriteNames);
    }

    public List<String> getCustomRecipeNames() {
        return customRecipeNames;
    }

    public void setCustomRecipeNames(List<String> customRecipeNames) {
        this.customRecipeNames = List.copyOf(customRecipeNames);
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public boolean isProfileSuccessful() {
        return profileSuccessful;
    }

    public void setProfileSuccessful(boolean profileSuccessful) {
        this.profileSuccessful = profileSuccessful;
    }
}
