package interface_adapter.generate_outfit;

import use_case.generate_outfit.GenerateOutfitOutputBoundary;
import use_case.generate_outfit.GenerateOutfitOutputData;

public class GenerateOutfitPresenter implements GenerateOutfitOutputBoundary {


    private final GenerateOutfitViewModel generateOutfitViewModel;
    public GenerateOutfitPresenter(GenerateOutfitViewModel viewModel) {
        this.generateOutfitViewModel = viewModel;
    }

    public void presentOptions(GenerateOutfitOutputData outputData) {
        GenerateOutfitState state = generateOutfitViewModel.getState();

        state.setAvailableTops(outputData.getAvailableTops());
        state.setAvailableBottoms(outputData.getAvailableBottoms());
        state.setAvailableStyles(outputData.getAvailableStyles());

        generateOutfitViewModel.setState(state);
        generateOutfitViewModel.firePropertyChanged();
    }
}
