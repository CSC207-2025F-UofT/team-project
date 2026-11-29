package use_case.view_profile;

import entity.User;

public class ViewProfileInteractor implements ViewProfileInputBoundary{
    private final ViewProfileUserDataAccessInterface userDataAccess;
    private final ViewProfileOutputBoundary presenter;

    public ViewProfileInteractor(ViewProfileUserDataAccessInterface userDataAccess,
                                 ViewProfileOutputBoundary presenter) {
        this.userDataAccess = userDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        String username = userDataAccess.getCurrentUsername();
        if (username == null) {
            presenter.prepareFailView("Please log in first.");
            return;
        }

        User user = userDataAccess.get(username);

        ViewProfileOutputData outputData = new ViewProfileOutputData(
                user.getUsername(),
                user.getProfilePicturePath(),
                user.getLevel(),
                user.getExp(),
                user.getExpToNextLevel());
        presenter.prepareSuccessView(outputData);
    }
}
