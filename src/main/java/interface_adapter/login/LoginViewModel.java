package interface_adapter.login;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
public class LoginViewModel {
    private int id=-1;
    private String userName;
    private String message;
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    public String getUserName() {
        return userName;
    }

    public String getMessage() {
        return message;
    }

    public int getId() {
        return id;
    }
    public void setModel(int id, String userName, String message){
        this.id = id;
        this.userName = userName;
        this.message = message;

        // Notify the view after every completed attempt.
        support.firePropertyChange("result", null, this);
    }
    public boolean isSuccessful() {
        return id >= 0;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
