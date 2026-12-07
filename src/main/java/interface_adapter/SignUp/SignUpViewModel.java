package interface_adapter.SignUp;

import interface_adapter.ViewModel;
import interface_adapter.ViewNames;


/**
 * Maintains the state of the sign up view.
 */
public class SignUpViewModel extends ViewModel<SignUpState> {

  public SignUpViewModel() {
    super(ViewNames.SIGN_UP);
    setState(new SignUpState());
  }
}
