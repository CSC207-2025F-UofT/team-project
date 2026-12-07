package interface_adapter.create_shared_document;

import interface_adapter.ViewManagerModel;
import interface_adapter.editor.EditorViewModel;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.open_document.OpeningViewModel;
import use_case.create_shared_document.CreateSharedDocumentOutputBoundary;
import use_case.create_shared_document.CreateSharedDocumentOutputData;

/**
 * The Presenter for the Create Shared Document Use Case.
 */
public class CreateSharedDocumentPresenter implements CreateSharedDocumentOutputBoundary {

    private final ViewManagerModel viewManagerModel;
    private final LoginViewModel loginViewModel;
    private final LoggedInViewModel loggedInViewModel;
    private final OpeningViewModel openingViewModel;

    public CreateSharedDocumentPresenter(ViewManagerModel viewManagerModel,
                             LoginViewModel loginViewModel,
                             LoggedInViewModel loggedInViewModel,
                             OpeningViewModel openingViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.loginViewModel = loginViewModel;
        this.loggedInViewModel = loggedInViewModel;
        this.openingViewModel = openingViewModel;
    }

    @Override
    public void prepareSuccessView(CreateSharedDocumentOutputData outputData) {
        loggedInViewModel.getState().setUsername(outputData.getUsername());
        loggedInViewModel.notifyStateChanged();

        loginViewModel.setState(new LoginState());
        loginViewModel.notifyStateChanged();

        openingViewModel.addAccessibleDocumentName(outputData.getDocumentName());
        openingViewModel.setCurrentDocument(outputData.getDocumentName(), outputData.getContents());

        viewManagerModel.setState(EditorViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        loginViewModel.getState().setLoginError(errorMessage);
        loginViewModel.notifyStateChanged();
    }
}
