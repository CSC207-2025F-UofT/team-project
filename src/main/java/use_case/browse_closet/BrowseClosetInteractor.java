package use_case.browse_closet;

import java.util.ArrayList;
import java.util.List;
import entity.Category;
import entity.ClothingItem;

/**
 * TODO: RIE
 */
public class BrowseClosetInteractor implements BrowseClosetInputBoundary {
    private final BrowseClosetDataAccessInterface wardrobe;
    private final BrowseClosetOutputBoundary presenter;

    public BrowseClosetInteractor(BrowseClosetDataAccessInterface wardrobe,
                                  BrowseClosetOutputBoundary presenter) {
        this.wardrobe = wardrobe;
        this.presenter = presenter;
    }

    @Override
    public void execute(BrowseClosetInputData inputData) {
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

        presenter.prepareSuccessView(new BrowseClosetOutputData(visibleItems, allItems.size(), topCount, bottomCount));
    }
}