package use_case.profile_creation;

import data_access.InMemoryUserDataAccessObject;
import entity.Tutor;
import entity.UserFactory;

/**
 * The Signup Interactor.
 */
public class ProfileCreationInteractor implements ProfileInputBoundary {
    private final InMemoryUserDataAccessObject profileDataAccessObject;
    private final ProfileOutputBoundary userPresenter;
    private final UserFactory userFactory;

    public ProfileCreationInteractor(InMemoryUserDataAccessObject profileDataAccessInterface,
                                     ProfileOutputBoundary profileOutputBoundary,
                                     UserFactory userFactory) {
        this.profileDataAccessObject = profileDataAccessInterface;
        this.userPresenter = profileOutputBoundary;
        this.userFactory = userFactory;
    }

    @Override
    public void execute(ProfileInputData profileInputData) {
        if (profileDataAccessObject.existsByName(profileInputData.getTutorName())) {
            userPresenter.prepareFailView("Name is taken. Choose another!");
        }
        else if ("".equals(profileInputData.getTutorName())) {
            userPresenter.prepareFailView("New password cannot be empty");
        }
        else if (profileInputData.getRate()==0) {
            userPresenter.prepareFailView("Please enter a valid hourly charge.");
        }
        else {
            final Tutor tutor = userFactory.createTutor(profileDataAccessObject.getCurrentUsername(), profileDataAccessObject.getPassword(), ProfileInputData.getTutorName(),
                    profileInputData.getDescription(), profileInputData.getProgram(), profileInputData.getYear(),
                    profileInputData.getCourses(), profileInputData.getRate(), profileInputData.getContact());
            profileDataAccessObject.save(tutor);

            final ProfileOutputData profileOutputData = new ProfileOutputData(
                    tutor.getTutorName(),
                    profileInputData.getProgram(),
                    profileInputData.getYear(),
                    profileInputData.getRate(),
                    profileInputData.getCourses(),
                    profileInputData.getDescription(),
                    profileInputData.getContact());
            userPresenter.prepareSuccessView(profileOutputData);
        }
    }

    @Override
    public void switchToStudentLoggedInView() {
        userPresenter.switchToStudentLoggedInView();
    }
}