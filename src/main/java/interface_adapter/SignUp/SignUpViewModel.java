package interface_adapter.SignUp;

import interface_adapter.ViewModel;
import interface_adapter.ViewNames;


public class SignUpViewModel extends ViewModel<SignUpState> {

    public SignUpViewModel() {
        super(ViewNames.SIGN_UP);
        setState(new SignUpState());
    }
}
