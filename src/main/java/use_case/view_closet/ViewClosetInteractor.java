package use_case.view_closet;

import java.util.ArrayList;
import java.util.List;
import entity.Category;
import entity.ClothingItem;

/**
 * TODO: RIE
 */
public class ViewClosetInteractor implements ViewClosetInputBoundary {
    private final ViewClosetDataAccessInterface wardrobe;
    private final ViewClosetOutputBoundary presenter;

    public ViewClosetInteractor(ViewClosetDataAccessInterface wardrobe,
                                ViewClosetOutputBoundary presenter) {
        this.wardrobe = wardrobe;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewClosetInputData inputData) {
        List<ClothingItem> allItems = wardrobe.getAllItems();

        int topCount = 0;
        int bottomCount = 0;

        for (ClothingItem item : allItems) {
            if (item.getCategory() == Category.TOP) {
                topCount ++;
            } else if (item.getCategory() == Category.BOTTOM) {
                bottomCount ++;
            }
        }

        List<ClosetItemData> visibleItems = new ArrayList<>();

        for (ClothingItem item : allItems) {
            boolean matches;
            switch (inputData.getFilter()) {
                case ALL:
                    matches = true;
                    break;
                case TOPS:
                    matches = item.getCategory() == Category.TOP;
                    break;
                case BOTTOMS:
                    matches = item.getCategory() == Category.BOTTOM;
                    break;
                default:
                    throw new IllegalArgumentException("Unknown closet filter");
            }
            if (matches) {
                visibleItems.add(new ClosetItemData(
                        item.getName(),
                        item.getCategory().toString(),
                        item.getColor(),
                        item.getImagePath()));
            }
        } // end of loop

        presenter.prepareSuccessView(new ViewClosetOutputData(visibleItems, allItems.size(), topCount, bottomCount));
    }
}