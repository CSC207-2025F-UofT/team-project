package interface_adapter.reset_password;

import java.util.ArrayList;
import java.util.List;

public class ResetPasswordViewModel {
    private final List<ResetPasswordViewModelListener> listeners = new ArrayList<>();
    public static String VIEW_NAME = "ResetPassword";
    public enum ResetPasswordViewActions{
        CLEAR_FIELDS,
        MESSAGE,
        NONE
    };
    private ResetPasswordViewActions action =  ResetPasswordViewActions.NONE;
    private String message;

    public ResetPasswordViewActions getAction(){
        return action;
    }

    public void setAction(ResetPasswordViewActions action){
        this.action = action;
    }

    public void addListener(ResetPasswordViewModelListener resetPasswordViewModelListener) {
        listeners.add(resetPasswordViewModelListener);
    }

    public void notifyStateChanged(){
        for (ResetPasswordViewModelListener listener : listeners){
            listener.stateChanged();
        }
    }

    public void setMessage(String message){
        this.message = message;
    }

    public String getMessage(){
        return message;
    }
}
