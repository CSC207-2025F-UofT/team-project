package InterfaceAdapter.ViewUserData;

import UseCases.ViewUserData.ViewUserDataInputBoundary;

public class ViewUserDataController implements ViewUserDataInputBoundary {
    private final ViewUserDataInputBoundary interactor;

    public ViewUserDataController(ViewUserDataInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String username) {
        interactor.execute(username);
    }
}
