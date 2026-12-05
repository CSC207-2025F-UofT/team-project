package interface_adapter.generate_outfit;

import interface_adapter.ViewModel;
import interface_adapter.ViewNames;

public class GenerateOutfitViewModel extends ViewModel<GenerateOutfitState> {

    public GenerateOutfitViewModel() {
        super(ViewNames.QUESTIONNAIRE);
        setState(new GenerateOutfitState());
    }
}