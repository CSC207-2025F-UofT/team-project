package org.accessgraph.interface_adapter.manage_profile;

import org.accessgraph.use_case.manage_profile.ManageProfileInputBoundary;
import org.accessgraph.use_case.manage_profile.ManageProfileInputData;

/** Turns the form settings into input for the profile use case. */
public final class ManageProfileController {
    private final ManageProfileInputBoundary interactor;

    public ManageProfileController(ManageProfileInputBoundary interactor) {
        this.interactor = interactor;
    }

    /** Restores the saved profile. Called once when the application starts, before any search. */
    public void load() {
        interactor.load();
    }

    public void save(boolean wheelchairRequired, boolean stairsAllowed, boolean escalatorsAllowed,
                     int maxTransfers) {
        interactor.save(new ManageProfileInputData(wheelchairRequired, stairsAllowed, escalatorsAllowed,
                maxTransfers));
    }
}
