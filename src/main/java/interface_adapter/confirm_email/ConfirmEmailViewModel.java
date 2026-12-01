package interface_adapter.confirm_email;

import java.util.ArrayList;
import java.util.List;

public class ConfirmEmailViewModel {

    public final static String VIEW_NAME = "confirm email";
    private final List<ConfirmEmailViewModelListener> listeners = new ArrayList<>();
    private String errorMessage = "";
    public enum ConfirmEmailViewActions{
        CLEAR_FIELDS,
        MESSAGE,
        NONE
    };
    private ConfirmEmailViewActions action = ConfirmEmailViewActions.NONE;

    public ConfirmEmailViewActions getAction() {
        return action;
    }

    public void setAction(ConfirmEmailViewActions action) {
        this.action = action;
    }

    public void setMessage(String errorMessage){
        this.errorMessage = errorMessage;
    }

    public String getMessage(){
        return errorMessage;
    }

    public void addListener(ConfirmEmailViewModelListener listener){
        listeners.add(listener);
    }

    public void notifyStateChanged(){
        for(ConfirmEmailViewModelListener listener : listeners){
            listener.stateChanged();
        }
    }
}
