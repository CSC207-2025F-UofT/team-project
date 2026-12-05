package interface_adapter.generate_outfit;

import interface_adapter.ViewModel;
import interface_adapter.ViewNames;
import use_case.algorithm.AlgorithmOutputData;

import java.util.List;

public class GeneratedOutfitViewModel extends ViewModel<List<AlgorithmOutputData.ItemData>> {
    public GeneratedOutfitViewModel() {
        super(ViewNames.OUTFIT);
        setState(List.of());
    }
}
