package interface_adapter.confirm_email;

import java.util.ArrayList;
import java.util.List;

public class ConfirmEmailViewModel {

    public String VIEW_NAME = "confirm email";
    private final List<ConfirmEmailViewModelListener> listeners = new ArrayList<>();
    private String errorMessage = "";

    public void setErrorMessage(String errorMessage){
        this.errorMessage = errorMessage;
    }

    public String getErrorMessage(){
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
