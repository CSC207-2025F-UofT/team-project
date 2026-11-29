package app;
import entity.UserFactory;
import frameworks_and_drivers.persistence.JsonUserDataAccess;
import frameworks_and_drivers.PasswordUtils;
import interface_adapter.signup.SignUpController;
import interface_adapter.signup.SignUpPresenter;
import interface_adapter.signup.SignUpViewModel;
import use_case.signup.SignUpInteractor;
import view.SignUpView;
import javax.swing.SwingUtilities;

public class SignUpApp {
    public static void open() {
        // Initialize and connect the components of the signup use case.
        SignUpViewModel model = new SignUpViewModel();

        SignUpPresenter presenter = new SignUpPresenter(model);

        SignUpInteractor interactor = new SignUpInteractor(new JsonUserDataAccess(),
                presenter, new PasswordUtils(), new UserFactory());

        SignUpController controller = new SignUpController(interactor);

        new SignUpView(controller, model).setVisible(true);
    }
}
