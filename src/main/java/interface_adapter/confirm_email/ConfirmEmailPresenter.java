package interface_adapter.confirm_email;

import interface_adapter.ViewManagerModel;
import interface_adapter.register.RegisterState;
import interface_adapter.register.RegisterViewModel;
import use_case.confirm_email.ConfirmEmailOutputBoundary;
import use_case.confirm_email.ConfirmEmailOutputData;

public class ConfirmEmailPresenter implements ConfirmEmailOutputBoundary {

    private final ConfirmEmailViewModel confirmEmailViewModel;
    private final ViewManagerModel viewManagerModel;
    private final RegisterViewModel registerViewModel;

    public ConfirmEmailPresenter(ConfirmEmailViewModel confirmEmailViewModel, ViewManagerModel viewManagerModel,
                                 RegisterViewModel registerViewModel) {
        this.confirmEmailViewModel = confirmEmailViewModel;
        this.viewManagerModel = viewManagerModel;
        this.registerViewModel = registerViewModel;
    }

    public void prepareSuccessView(){
        confirmEmailViewModel.setAction(ConfirmEmailViewModel.ConfirmEmailViewActions.CLEAR_FIELDS);
        confirmEmailViewModel.notifyStateChanged();

        RegisterState registerState = registerViewModel.getState();
        registerState.setAction(RegisterState.RegisterViewActions.CLEAR_FIELDS);
        registerViewModel.notifyStateChanged();

        viewManagerModel.setState("after confirmEmail");
        viewManagerModel.notifyViewChanged();
    }

    public void switchToRegisterView(){
        confirmEmailViewModel.setAction(ConfirmEmailViewModel.ConfirmEmailViewActions.CLEAR_FIELDS);
        confirmEmailViewModel.notifyStateChanged();

        viewManagerModel.setState(registerViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    public void prepareMessage(ConfirmEmailOutputData confirmEmailOutputData){
        confirmEmailViewModel.setMessage(confirmEmailOutputData.getMessage());
        confirmEmailViewModel.setAction(ConfirmEmailViewModel.ConfirmEmailViewActions.MESSAGE);
        confirmEmailViewModel.notifyStateChanged();
    }
}
