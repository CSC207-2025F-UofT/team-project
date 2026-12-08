package interface_adapter.view_applications;

import use_case.view_applications.ViewApplicationsInputBoundary;

public class ViewApplicationsController {

    private ViewApplicationsInputBoundary viewApplicationsUseCase;
    public ViewApplicationsController(ViewApplicationsInputBoundary viewApplicationsUseCase) {
        this.viewApplicationsUseCase = viewApplicationsUseCase;
    }

    public void viewApplications(){
        viewApplicationsUseCase.execute();
    }
}

