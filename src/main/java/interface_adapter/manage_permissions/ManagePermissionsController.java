package interface_adapter.manage_permissions;

import use_case.manage_permissions.ManagePermissionsInputBoundary;

public class ManagePermissionsController {
    private final ManagePermissionsInputBoundary interactor;

    public ManagePermissionsController(ManagePermissionsInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute() {
        interactor.execute();
    }
}
