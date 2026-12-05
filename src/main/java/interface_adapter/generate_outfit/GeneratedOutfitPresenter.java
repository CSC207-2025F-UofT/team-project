package interface_adapter.generate_outfit;

import entity.ClothingItem;
import entity.Outfit;
import interface_adapter.ViewModel;
import use_case.algorithm.AlgorithmOutputBoundary;
import use_case.algorithm.AlgorithmOutputData;
import view.GeneratedOutfitView;
import interface_adapter.ViewManagerModel;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class GeneratedOutfitPresenter implements AlgorithmOutputBoundary {
    private final GeneratedOutfitViewModel viewModel;
    private final ViewManagerModel viewManagerModel;
    private final Consumer<String> showError;

    public GeneratedOutfitPresenter(GeneratedOutfitViewModel viewModel,
                                    ViewManagerModel viewManagerModel,
                                    Consumer<String> showError) {
        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
        this.showError = showError;
    }

    @Override
    public void prepareSuccessView(AlgorithmOutputData outputData) {
        final Outfit outfit = outputData.getOutfit();
        if (outfit == null) {
            prepareFailView("No outfit could be generated.");
            return;
        }

        final List<ClothingItem> items = new ArrayList<>();
        items.add(outfit.getTop());

        final ClothingItem bottom = outfit.getBottom();
        if(bottom != null) {
            items.add(bottom);
        }

        items.addAll(outfit.getLayers());
        viewModel.setState(List.copyOf(items));

        viewModel.firePropertyChanged();

        viewManagerModel.setState(viewModel.getViewName());
        viewManagerModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        showError.accept(errorMessage);
    }


    }