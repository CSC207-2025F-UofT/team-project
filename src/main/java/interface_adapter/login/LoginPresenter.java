package interface_adapter.login;

import use_case.login.LoginOutputBoudary;
import use_case.login.LoginOutputData;

public class LoginPresenter implements LoginOutputBoudary {
    private final LoginViewModel viewModel;

    public LoginPresenter(LoginViewModel viewModel){
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(LoginOutputData outputData){
        // Pass success information to ViewModel
        viewModel.setModel(outputData.getUserId(),outputData.getUserName(),"Login Successfully");
    }

    @Override
    public  void prepareFailureView(String message){
        // Pass failure information to ViewModel
        viewModel.setModel(-1, "", message);
    }
}
