package app;

import java.awt.CardLayout;
import javax.swing.*;

import data_access.InMemoryUserDataAccessObject;
import entity.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.logged_in.*;
import interface_adapter.profile_creation.ProfileCreationController;
import interface_adapter.profile_creation.ProfileCreationPresenter;
import interface_adapter.profile_creation.ProfileCreationViewModel;
import use_case.logged_in.StudentLoggedInInteractor;
import use_case.logged_in.TutorLoggedInInteractor;
import use_case.profile_creation.ProfileCreationInteractor;
import view.MakeProfileView;
import view.StudentLoggedInView;
import view.TutorLoggedInView;
import view.ViewManager;

public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();

    private final StudentLoggedInViewModel studentLoggedInViewModel = new StudentLoggedInViewModel();
    private final TutorLoggedInViewModel tutorLoggedInViewModel = new TutorLoggedInViewModel();
    private final ProfileCreationViewModel profileCreationViewModel = new ProfileCreationViewModel();

    private final InMemoryUserDataAccessObject profileDataAccessObject =
            new InMemoryUserDataAccessObject();
    private final UserFactory userFactory = new UserFactory();

    private MakeProfileView profileCreationView;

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

    public AppBuilder addStudentLoggedInUseCase() {
        final StudentLoggedInPresenter presenter =
                new StudentLoggedInPresenter(viewManagerModel, profileCreationViewModel);
        final StudentLoggedInInteractor interactor = new StudentLoggedInInteractor(presenter);
        final StudentLoggedInController controller = new StudentLoggedInController(interactor);
        studentLoggedInView.setStudentLoggedInController(controller);
        return this;
    }

    private TutorLoggedInView tutorLoggedInView;

    public AppBuilder addTutorLoggedInView() {
        tutorLoggedInView = new TutorLoggedInView(tutorLoggedInViewModel);
        cardPanel.add(tutorLoggedInView, tutorLoggedInViewModel.getViewName());
        return this;
    }

    public AppBuilder addTutorLoggedInUseCase() {
        final TutorLoggedInPresenter presenter = new TutorLoggedInPresenter(
                viewManagerModel, profileCreationViewModel, tutorLoggedInViewModel);
        final TutorLoggedInInteractor interactor = new TutorLoggedInInteractor(presenter);
        final TutorLoggedInController controller = new TutorLoggedInController(interactor);
        tutorLoggedInView.setTutorLoggedInController(controller);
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

    public JFrame build() {
        final JFrame frame = new JFrame("Tutor Advertising Platform");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 800);
        frame.setLocationRelativeTo(null);
        frame.add(cardPanel);

        // THIS IS TEMPORARY!! pretending someone's logged in until integrated with login system.
        studentLoggedInViewModel.getState().setUsername("testuser");

        viewManagerModel.setState(studentLoggedInViewModel.getViewName());
        viewManagerModel.notifyViewChanged();
        return frame;
    }
}