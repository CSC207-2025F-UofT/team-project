package interface_adapter.signup;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class SignUpViewModel {
    private String message = "";
    private boolean successful;
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    public String getMessage() {
        return message;
    }

    public boolean isSuccessful() {
        return successful;
    }

    public void setResult(boolean successful, String message) {
        this.successful = successful;
        this.message = message;

        // Notify the view after every completed attempt.
        support.firePropertyChange("result", null, this);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
