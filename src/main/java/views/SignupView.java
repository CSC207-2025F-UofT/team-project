package views;

import interface_adapter.signup.SignupViewModel;

import javax.swing.*;

import interface_adapter.signup.SignupViewModelListener;

public class SignupView extends JPanel implements SignupViewModelListener {
    private final SignupViewModel signupViewModel;

    public SignupView(SignupViewModel signupViewModel) {
        this.signupViewModel = signupViewModel;
    }

    public void stateChanged() {}

}
