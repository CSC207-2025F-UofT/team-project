package InterfaceAdapter.Homepage;

import UseCases.ViewHomepage.ViewHomepageInputBoundary;

public class HomepageController {
    private final ViewHomepageInputBoundary viewHomepageInteractor;

    public HomepageController(ViewHomepageInputBoundary viewHomepageInteractor) {
        this.viewHomepageInteractor = viewHomepageInteractor;
    }

    public void execute() {
        viewHomepageInteractor.execute();
    }
}
