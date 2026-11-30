package interface_adapter.generate_outfit;

import interface_adapter.ViewManagerModel;
import use_case.algorithm.AlgorithmInputData;
import use_case.algorithm.AlgorithmInputData;

import java.util.ArrayList;
import java.util.List;

public class GenerateOutfitController {

    private AlgorithmInputData algorithmInput;
    public void setInputData(AlgorithmInputData inputData) {
        this.algorithmInput = inputData;
    }
    public List<String> availableTops = new ArrayList<>();
    public List<String> availableBottoms = new ArrayList<>();
    public List<String> availableStyles = new ArrayList<>();
    private final ViewManagerModel viewManagerModel;

    public GenerateOutfitController(ViewManagerModel model) {
        this.viewManagerModel = model;
    }

    public void execute(String top, String bottom, String style, String layered) {
//        algorithmInput.setPreferences(top, bottom, style, layered);
    }

    public void addTopColor(String top) {
        if (!availableTops.contains(top)) {
            availableTops.add(top);
        }
    }
    public void addBottomColor( String bottom) {
        if (!availableBottoms.contains(bottom)) {
            availableBottoms.add(bottom);
        }
    }
    public void addStyle(String style) {
        if (!availableStyles.contains(style)) {
            availableStyles.add(style);
        }
    }

    public void switchTo(String viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.firePropertyChanged();
    }

}
