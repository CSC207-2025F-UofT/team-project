package interface_adapter.forgot_password;

import frameworks_and_drivers.ForgotPasswordView;

import java.util.ArrayList;
import java.util.List;

public class ForgotPasswordViewModel {

    private String error;
    public enum ForgotPasswordViewActions{
            CLEAR_FIELDS,
            MESSAGE,
            NONE
    };

    private String errorMessage;

    private ForgotPasswordViewActions action = ForgotPasswordViewActions.NONE;

    public static final String VIEW_NAME = "forgot password";

    private List<ForgotPasswordView> listeners = new ArrayList<>();

    public void addListener(ForgotPasswordView forgotPasswordView){
        listeners.add(forgotPasswordView);
    }

    public ForgotPasswordViewActions getAction(){
        return action;
    }

    public void setAction(ForgotPasswordViewActions action){
        this.action = action;
    }

    public void setErrorMessage(String errorMessage){
        this.errorMessage = errorMessage;
    }

    public String getErrorMessage(){
        return errorMessage;
    }

    public void notifyViewChanged(){
        for(ForgotPasswordView listener : listeners){
            listener.stateChanged();
        }
    }
}
