package app;

import java.awt.CardLayout;
import javax.swing.*;

import database.InMemoryReviewDataAccessObject;
import database.InMemoryUserDataAccessObject;
import entities.Tutor; // TEMPORARY : Test purposes
import entities.User; // TEMPORARY : Test purposes
import entities.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.edit_review.EditReviewController;
import interface_adapter.edit_review.EditReviewPresenter;
import interface_adapter.edit_review.EditReviewViewModel;
import interface_adapter.leave_review.LeaveReviewController;
import interface_adapter.leave_review.LeaveReviewPresenter;
import interface_adapter.leave_review.LeaveReviewViewModel;
import interface_adapter.logged_in.*;
import interface_adapter.profile_creation.ProfileCreationController;
import interface_adapter.profile_creation.ProfileCreationPresenter;
import interface_adapter.profile_creation.ProfileCreationViewModel;
import use_case.edit_review.EditReviewInteractor;
import use_case.leave_review.LeaveReviewInteractor;
import use_case.logged_in.LoggedInInteractor;
import use_case.profile_creation.ProfileCreationInteractor;
import view.*;

public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();

    private final StudentLoggedInViewModel studentLoggedInViewModel = new StudentLoggedInViewModel();
    private final TutorLoggedInViewModel tutorLoggedInViewModel = new TutorLoggedInViewModel();
    private final ProfileCreationViewModel profileCreationViewModel = new ProfileCreationViewModel();
    
    private final LeaveReviewViewModel leaveReviewViewModel = new LeaveReviewViewModel();
    private final EditReviewViewModel editReviewViewModel = new EditReviewViewModel();

    private final InMemoryUserDataAccessObject profileDataAccessObject =
            new InMemoryUserDataAccessObject();
    private final UserFactory userFactory = new UserFactory();
    private final InMemoryReviewDataAccessObject reviewDataAccessObject = 
            new InMemoryReviewDataAccessObject();

    private MakeProfileView profileCreationView;
    
    private LeaveReviewPanel leaveReviewPanel;
    private EditReviewPanel editReviewPanel;

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
        new ViewManager(cardPanel, cardLayout, viewManagerModel);
    }

    private StudentLoggedInView studentLoggedInView;

    public AppBuilder addStudentLoggedInView() {
        studentLoggedInView = new StudentLoggedInView(studentLoggedInViewModel);
        cardPanel.add(studentLoggedInView, studentLoggedInView.getViewName());
        return this;
    }

    private TutorLoggedInView tutorLoggedInView;

    public AppBuilder addTutorLoggedInView() {
        tutorLoggedInView = new TutorLoggedInView(tutorLoggedInViewModel);
        cardPanel.add(tutorLoggedInView, tutorLoggedInViewModel.getViewName());
        return this;
    }

    public AppBuilder addLoggedInUseCase() {
        final LoggedInPresenter presenter = new LoggedInPresenter(
                viewManagerModel, profileCreationViewModel, tutorLoggedInViewModel);
        final LoggedInInteractor interactor = new LoggedInInteractor(presenter);
        final LoggedInController controller = new LoggedInController(interactor);
        studentLoggedInView.setLoggedInController(controller);
        tutorLoggedInView.setLoggedInController(controller);
        return this;
    }

    public AppBuilder addProfileCreationView() {
        profileCreationView = new MakeProfileView(profileCreationViewModel);
        cardPanel.add(profileCreationView, profileCreationView.getViewName());
        return this;
    }

    public AppBuilder addProfileCreationUseCase() {
        final ProfileCreationPresenter presenter = new ProfileCreationPresenter(
                viewManagerModel, profileCreationViewModel,
                studentLoggedInViewModel, tutorLoggedInViewModel);
        final ProfileCreationInteractor interactor = new ProfileCreationInteractor(
                profileDataAccessObject, presenter, userFactory);
        final ProfileCreationController controller = new ProfileCreationController(interactor);
        profileCreationView.setProfileCreationController(controller);
        return this;
    }
    
    public AppBuilder addLeaveReviewUseCase() {
        final LeaveReviewPresenter presenter = new LeaveReviewPresenter(leaveReviewViewModel, editReviewViewModel);
        final LeaveReviewInteractor interactor = new LeaveReviewInteractor(reviewDataAccessObject, presenter);
        final LeaveReviewController controller = new LeaveReviewController(interactor);
        leaveReviewPanel = new LeaveReviewPanel(leaveReviewViewModel, controller);
        
        // TEMPORARY: test data until integrated with login/profile
        reviewDataAccessObject.saveUser(new User("testuser", "pw"));
        reviewDataAccessObject.saveTutor(new Tutor("testtutor", "pw"));
        leaveReviewPanel.setUsernameReviewer("testuser");
        leaveReviewPanel.setUsernameTutor("testtutor");
        //

        return this;
    }
    
    public AppBuilder addEditReviewUseCase() {
        final EditReviewPresenter presenter = new EditReviewPresenter(editReviewViewModel, leaveReviewViewModel);
        final EditReviewInteractor interactor = new EditReviewInteractor(reviewDataAccessObject, presenter);
        final EditReviewController controller = new EditReviewController(interactor);
        editReviewPanel = new EditReviewPanel(editReviewViewModel, controller);
        
        // TEMPORARY: test data until integrated with login/profile
        editReviewPanel.setUsernameReviewer("testuser");
        editReviewPanel.setUsernameTutor("testtutor");
        //
        
        JPanel reviewSection = new JPanel();
        reviewSection.setLayout(new BoxLayout(reviewSection, BoxLayout.Y_AXIS));
        reviewSection.add(leaveReviewPanel);
        reviewSection.add(editReviewPanel);
        cardPanel.add(reviewSection, leaveReviewViewModel.getViewName());
        
        return this;
    }

    public JFrame build() {
        final JFrame frame = new JFrame("Tutor Advertising Platform");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 700);
        frame.setLocationRelativeTo(null);
        frame.add(cardPanel);

        // THIS IS TEMPORARY!! pretending someone's logged in until integrated with login system.
        studentLoggedInViewModel.getState().setUsername("testuser");

        // viewManagerModel.setState(studentLoggedInViewModel.getViewName());
        // TEMPORARY: show leave review panel for testing. Revert before PR!
        viewManagerModel.setState(leaveReviewViewModel.getViewName());
        viewManagerModel.notifyViewChanged();
        return frame;
    }
}