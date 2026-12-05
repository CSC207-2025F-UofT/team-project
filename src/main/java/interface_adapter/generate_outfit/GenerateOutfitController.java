package interface_adapter.generate_outfit;

import data_access.ClosetData;
import entity.Category;
import entity.ClothingItem;
import interface_adapter.ViewManagerModel;
import use_case.generate_outfit.GenerateOutfitInputBoundary;
import java.util.ArrayList;
import java.util.List;

public class GenerateOutfitController {

//    private final List<String> availableTops = new ArrayList<>();
//    private final List<String> availableBottoms = new ArrayList<>();
//    private final List<String> availableStyles = new ArrayList<>();
    private final ViewManagerModel viewManagerModel;
    private final GenerateOutfitInputBoundary interactor;

    public GenerateOutfitController(ViewManagerModel model, GenerateOutfitInputBoundary interactor) {
        this.viewManagerModel = model;
        this.interactor = interactor;
    }
//
//    public List<String> getAvailableTops() {return this.availableTops;}
//    public List<String> getAvailableBottoms() {return this.availableBottoms;}
//    public List<String> getAvailableStyles() {return this.availableStyles;}
//
//
//    public void addTopColor(String top) {
//        if (!availableTops.contains(top)) {
//            availableTops.add(top);
//        }
//    }
//    public void addBottomColor( String bottom) {
//        if (!availableBottoms.contains(bottom)) {
//            availableBottoms.add(bottom);
//        }
//    }
//    public void addStyle(String style) {
//        if (!availableStyles.contains(style)) {
//            availableStyles.add(style);
//        }
//    }

    public void switchTo(String viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.firePropertyChanged();
    }

    public void reloadOptions() {
        interactor.reloadOptions();
    }

}
