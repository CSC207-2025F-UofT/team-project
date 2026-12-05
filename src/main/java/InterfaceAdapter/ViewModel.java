package InterfaceAdapter;

public interface ViewModel {
    State getState();
    void setState(State state);
    void addListener(ViewModelListener listener);
    void notifyStateChanged();
}
