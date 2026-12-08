package interface_adapter.remove_pet;

import interface_adapter.ViewModel;

public class RemovePetViewModel extends ViewModel<RemovePetState> {
    public static final String VIEW_NAME = "remove pet";

    public RemovePetViewModel(){
        super(VIEW_NAME);
        setState(new RemovePetState());
    }

}
