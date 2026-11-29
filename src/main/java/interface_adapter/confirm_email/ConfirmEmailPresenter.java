package interface_adapter.confirm_email;

import use_case.confirm_email.ConfirmEmailOutputBoundary;
import use_case.confirm_email.ConfirmEmailOutputData;

public class ConfirmEmailPresenter implements ConfirmEmailOutputBoundary {

    private final ConfirmEmailViewModel confirmEmailViewModel;

    public ConfirmEmailPresenter(ConfirmEmailViewModel confirmEmailViewModel) {
        this.confirmEmailViewModel = confirmEmailViewModel;
    }

    public void prepareSuccessView(){
        //temporary implementation
        confirmEmailViewModel.setMessage("");
        confirmEmailViewModel.notifyStateChanged();
    }

    public void switchToRegisterView(){

    }

    public void prepareFailView(ConfirmEmailOutputData confirmEmailOutputData){
        prepareMessage(confirmEmailOutputData);
    }

    public void prepareSuccessMessage(ConfirmEmailOutputData confirmEmailOutputData){
        prepareMessage(confirmEmailOutputData);
    }

    private void prepareMessage(ConfirmEmailOutputData confirmEmailOutputData){
        confirmEmailViewModel.setMessage(confirmEmailOutputData.getMessage());
        confirmEmailViewModel.notifyStateChanged();
    }
}
