package interface_adapter.adopter;

import interface_adapter.ViewModel;

public class AdopterViewModel extends ViewModel<AdopterState> {
    public AdopterViewModel() {
        super("adopter");
        setState(new AdopterState());
    }
}
