package org.example.cocktailcraft.interface_adapter.profile;

import org.example.cocktailcraft.use_case.profile.ProfileInputBoundary;

public class ProfileController {

    private final ProfileInputBoundary profileInteractor;

    public ProfileController(ProfileInputBoundary profileInteractor) {
        this.profileInteractor = profileInteractor;
    }

    public void execute() {
        profileInteractor.execute();
    }
}
