package interface_adapter.generate_outfit;

import data_access.ClosetData;
import entity.Category;
import entity.ClothingItem;
import interface_adapter.ViewManagerModel;
import use_case.algorithm.AlgorithmInputData;
import java.util.ArrayList;
import java.util.List;

public class GenerateOutfitController {

    private AlgorithmInputData algorithmInput;
    public void setInputData(AlgorithmInputData inputData) {
        this.algorithmInput = inputData;
    }
    private final List<String> availableTops = new ArrayList<>();
    private final List<String> availableBottoms = new ArrayList<>();
    private final List<String> availableStyles = new ArrayList<>();
    private final ViewManagerModel viewManagerModel;
    private final ClosetData closetData;

    public GenerateOutfitController(ViewManagerModel model, ClosetData data) {
        this.viewManagerModel = model;
        this.closetData = data;
    }

    public void execute(String top, String bottom, String style, String layered) {
//        algorithmInput.setPreferences(top, bottom, style, layered);
    }

    public List<String> getAvailableTops() {return this.availableTops;}
    public List<String> getAvailableBottoms() {return this.availableBottoms;}
    public List<String> getAvailableStyles() {return this.availableStyles;}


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

    public void reloadOptions() {
        List<ClothingItem> allClothes =
                closetData.getAllItems(closetData.getCurrentUsername());

        availableTops.clear();
        availableBottoms.clear();
        availableStyles.clear();

        for (ClothingItem item : allClothes) {
            if (item.getCategory() == Category.TOP) {
                addTopColor(item.getColor());
            } else if (item.getCategory() == Category.BOTTOM) {
                addBottomColor(item.getColor());
            }

            addStyle(item.getStyle());
        }
    }

}
