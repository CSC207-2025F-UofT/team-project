package interface_adapter.SignUp;

import interface_adapter.ViewModel;

public class SignViewModel extends ViewModel<SignUpState> {
    public SignUpViewModel(){
        super("sign up");
        setState(new SignUpState());
    }
}
