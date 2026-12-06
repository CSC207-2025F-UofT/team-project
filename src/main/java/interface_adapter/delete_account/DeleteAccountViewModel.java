package interface_adapter.delete_account;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class DeleteAccountViewModel {
    public static final String ACCOUNT_DELETED = "accountDeleted";
    public static final String ERROR = "deleteAccountError";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    private String message = "";
    private String error = "";

    public void setSuccess(String message) {
        this.message = message;
        this.error = "";
        support.firePropertyChange(ACCOUNT_DELETED, null, message);
    }

    public void setError(String error) {
        this.error = error;
        this.message = "";
        support.firePropertyChange(ERROR, null, error);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }

    public String getMessage() {
        return message;
    }

    public String getError() {
        return error;
    }
}
