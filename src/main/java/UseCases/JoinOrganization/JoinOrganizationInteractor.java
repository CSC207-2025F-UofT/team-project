package UseCases.JoinOrganization;

import UseCases.Core.UseCaseManager;

public class JoinOrganizationInteractor implements JoinOrganizationInputBoundary {
    private final JoinOrganizationUserDataAccessInterface userDataAccess;
    private final JoinOrganizationOutputBoundary presenter;

    public JoinOrganizationInteractor(
            JoinOrganizationUserDataAccessInterface userDataAccess,
            JoinOrganizationOutputBoundary presenter) {
        this.userDataAccess = userDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(JoinOrganizationInputData inputData) {
        // update the current org in core if user successfully joins an org
    }
}
