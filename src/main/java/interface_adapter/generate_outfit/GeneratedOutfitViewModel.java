package interface_adapter.generate_outfit;

import entity.ClothingItem;
import interface_adapter.ViewModel;
import interface_adapter.ViewNames;

import java.util.List;

public class GeneratedOutfitViewModel extends ViewModel<List<ClothingItem>> {
    public GeneratedOutfitViewModel() {
        super(ViewNames.OUTFIT);
        setState(List.of());
    }
}
