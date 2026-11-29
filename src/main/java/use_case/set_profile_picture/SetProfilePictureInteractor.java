package use_case.set_profile_picture;

import entity.User;

public class SetProfilePictureInteractor implements SetProfilePictureInputBoundary {
    private final SetProfilePictureUserDataAccessInterface userDataAccess;
    private final SetProfilePictureOutputBoundary presenter;

    public SetProfilePictureInteractor(SetProfilePictureUserDataAccessInterface userDataAccess,
                                       SetProfilePictureOutputBoundary presenter) {
        this.userDataAccess = userDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(SetProfilePictureInputData inputData) {
        String username = userDataAccess.getCurrentUsername();
        String path = inputData.getProfilePicturePath();

        if (username == null) {
            presenter.prepareFailView("Please log in!");
            return;
        }
        if (path == null || path.isBlank()) {
            presenter.prepareFailView("Please choose a picture.");
            return;
        }

        User user = userDataAccess.get(username);
        user.setProfilePicturePath(path);
        userDataAccess.save(user);
        presenter.prepareSuccessView(new SetProfilePictureOutputData(path));
    }
}