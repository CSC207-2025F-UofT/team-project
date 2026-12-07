package app;

import frameworks_and_drivers.persistence.JsonAccountDataAccess;
import interface_adapter.create_account.CreateAccountController;
import interface_adapter.create_account.CreateAccountPresenter;
import interface_adapter.create_account.CreateAccountViewModel;
import use_case.create_account.AccountDataAccessInterface;
import use_case.create_account.CreateAccountInputBoundary;
import use_case.create_account.CreateAccountInteractor;
import use_case.create_account.CreateAccountOutputBoundary;
import view.CreateAccountView;
import java.awt.Window;
import java.nio.file.Path;

/** Composition root for the Create Account use case. */
public final class CreateAccountApp {
    private CreateAccountApp() { }
    public static CreateAccountViewModel open(Window owner, int userProfileId, String[] currencyCodes) {
        CreateAccountViewModel model = new CreateAccountViewModel();
        CreateAccountOutputBoundary presenter = new CreateAccountPresenter(model);
        AccountDataAccessInterface dataAccess = new JsonAccountDataAccess(Path.of("data/Profiles.json"));
        CreateAccountInputBoundary interactor = new CreateAccountInteractor(dataAccess, presenter);
        CreateAccountController controller = new CreateAccountController(interactor);
        new CreateAccountView(owner, userProfileId, currencyCodes, controller, model).setVisible(true);
        return model;
    }
}
