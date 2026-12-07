package app;

import java.awt.CardLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.*;

import data_access.InMemoryReviewDataAccessObject;
import data_access.InMemoryUserDataAccessObject;
import entities.Tutor;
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

import data_access.FileUserDataAccessObject;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;

import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;

import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;

import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;

import use_case.logout.LogoutInputBoundary;
import use_case.logout.LogoutInteractor;
import use_case.logout.LogoutOutputBoundary;

import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInteractor;
import use_case.signup.SignupOutputBoundary;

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

    private final entity.UserFactory authUserFactory = new entity.UserFactory();

    private final FileUserDataAccessObject userDataAccessObject =
            new FileUserDataAccessObject("users.csv", authUserFactory);

    private SignupView signupView;
    private SignupViewModel signupViewModel;

    private LoginView loginView;
    private LoginViewModel loginViewModel;

    private LoggedInView loggedInView;
    private LoggedInViewModel loggedInViewModel;

    private StudentLoggedInView studentLoggedInView;
    private TutorLoggedInView tutorLoggedInView;

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
        new ViewManager(cardPanel, cardLayout, viewManagerModel);

        // Pre-populate mock tutors inside the constructor so they register properly
        try {
            // Tutor 1: John Doe
            Tutor tutor1 = new Tutor("john_math", "password");
            tutor1.setName("Chris P. Bacon");
            tutor1.setPrograms(new ArrayList<>(Arrays.asList("Computer Science", "Mathematics")));
            tutor1.setYear(3);
            tutor1.setRate(35);
            tutor1.setCourses(new ArrayList<>(Arrays.asList("CSC108", "MAT137")));
            tutor1.setDescription("Patient upper-year math and programming tutor specializing in algorithms and discrete math.");
            tutor1.setContact("baconator@mail.utoronto.ca");

            // Tutor 2: Sarah Jenkins
            Tutor tutor2 = new Tutor("sarah_chem", "password");
            tutor2.setName("Alex Lubczenko");
            tutor2.setPrograms(new ArrayList<>(Arrays.asList("Bioinformatics Specialist", "Ecology Minor")));
            tutor2.setYear(2);
            tutor2.setRate(40);
            tutor2.setCourses(new ArrayList<>(Arrays.asList("CHM135", "BIO120")));
            tutor2.setDescription("I suffered through lifesci so you dont have to!");
            tutor2.setContact("example@mail.utoronto.ca");

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public AppBuilder addSignupView() {
        signupViewModel = new SignupViewModel();
        signupView = new SignupView(signupViewModel);
        cardPanel.add(signupView, SignupViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoginView() {
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel);
        cardPanel.add(loginView, LoginViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoggedInView() {
        loggedInViewModel = new LoggedInViewModel();
        loggedInView = new LoggedInView(loggedInViewModel);
        cardPanel.add(loggedInView, LoggedInViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addSignupUseCase() {
        final SignupOutputBoundary signupOutputBoundary =
                new SignupPresenter(viewManagerModel, signupViewModel, loginViewModel);
        final SignupInputBoundary userSignupInteractor =
                new SignupInteractor(userDataAccessObject, signupOutputBoundary, authUserFactory);
        SignupController controller = new SignupController(userSignupInteractor);
        signupView.setSignupController(controller);
        return this;
    }

    public AppBuilder addLoginUseCase() {
        final LoginOutputBoundary loginOutputBoundary =
                new LoginPresenter(viewManagerModel, studentLoggedInViewModel, loginViewModel);
        final LoginInputBoundary loginInteractor =
                new LoginInteractor(userDataAccessObject, loginOutputBoundary);
        LoginController loginController = new LoginController(loginInteractor);
        loginView.setLoginController(loginController);
        return this;
    }

    public AppBuilder addLogoutUseCase() {
        final LogoutOutputBoundary logoutOutputBoundary = new LogoutPresenter(viewManagerModel,
                studentLoggedInViewModel, tutorLoggedInViewModel, loginViewModel);

        final LogoutInputBoundary logoutInteractor =
                new LogoutInteractor(userDataAccessObject, logoutOutputBoundary);

        final LogoutController logoutController = new LogoutController(logoutInteractor);
        studentLoggedInView.setLogoutController(logoutController);
        tutorLoggedInView.setLogoutController(logoutController);
        return this;
    }

    public AppBuilder addStudentLoggedInView() {
        // Pass both the view model and the review data access object here
        studentLoggedInView = new StudentLoggedInView(studentLoggedInViewModel, reviewDataAccessObject);
        cardPanel.add(studentLoggedInView, studentLoggedInView.getViewName());
        return this;
    }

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
        final LeaveReviewPresenter presenter = new LeaveReviewPresenter(leaveReviewViewModel,
                editReviewViewModel);
        final LeaveReviewInteractor interactor = new LeaveReviewInteractor(reviewDataAccessObject,
                presenter);
        final LeaveReviewController controller = new LeaveReviewController(interactor);
        leaveReviewPanel = new LeaveReviewPanel(leaveReviewViewModel, controller);

        return this;
    }

    public AppBuilder addEditReviewUseCase() {
        final EditReviewPresenter presenter = new EditReviewPresenter(editReviewViewModel,
                leaveReviewViewModel);
        final EditReviewInteractor interactor = new EditReviewInteractor(reviewDataAccessObject,
                presenter);
        final EditReviewController controller = new EditReviewController(interactor);
        editReviewPanel = new EditReviewPanel(editReviewViewModel, controller);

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

        viewManagerModel.setState(SignupViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
        return frame;
    }
}