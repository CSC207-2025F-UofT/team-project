package interface_adapter.join_shared_document;

import interface_adapter.ViewManagerModel;
import interface_adapter.editor.EditorViewModel;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.open_document.OpeningViewModel;
import use_case.join_shared_document.JoinSharedDocumentOutputBoundary;
import use_case.join_shared_document.JoinSharedDocumentOutputData;

/**
 * The Presenter for the Join Shared Document Use Case.
 */
public class JoinSharedDocumentPresenter implements JoinSharedDocumentOutputBoundary {

    private final ViewManagerModel viewManagerModel;
    private final LoginViewModel loginViewModel;
    private final LoggedInViewModel loggedInViewModel;
    private final OpeningViewModel openingViewModel;

    public JoinSharedDocumentPresenter(ViewManagerModel viewManagerModel,
                             LoginViewModel loginViewModel,
                             LoggedInViewModel loggedInViewModel,
                             OpeningViewModel openingViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.loginViewModel = loginViewModel;
        this.loggedInViewModel = loggedInViewModel;
        this.openingViewModel = openingViewModel;
    }

    @Override
    public void prepareSuccessView(JoinSharedDocumentOutputData outputData) {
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
