package use_case.profile_creation;

import database.InMemoryUserDataAccessObject;
import entities.Tutor;
import entities.UserFactory;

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
        if ("".equals(profileInputData.getTutorName())) {
            userPresenter.prepareFailView("Please enter a valid name.");
        }
        else if (profileInputData.getProgram().size() > 3) {
            userPresenter.prepareFailView("Maximum of 3 programs at UofT.");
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

    @Override
    public void switchToTutorLoggedInView() { userPresenter.switchToTutorLoggedInView();}
}