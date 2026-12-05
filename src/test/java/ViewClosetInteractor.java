/**
 * Unit tests for ViewClosetInteractor.
 * TODO: for rie
 */

import entity.Category;
import entity.ClothingItem;
import org.junit.jupiter.api.Test;
import use_case.browse_closet.BrowseClosetFilter;
import use_case.browse_closet.BrowseClosetInputData;
import use_case.browse_closet.BrowseClosetInteractor;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ViewClosetInteractorTest {
    private final ClothingItem hoodie = new ClothingItem(
            "1", "Hoodie", Category.TOP, "Hoodie",
            "Grey", "Casual", true, List.of(0), ""
    );
    private final ClothingItem jeans = new ClothingItem(
            "2", "Jeans", Category.BOTTOM, "Jeans",
            "Blue", "Casual", false, List.of(0), ""
    );

    @Test
    void allFilterReturnsBothItems() {
        assertEquals(List.of(hoodie, jeans), itemsFor(BrowseClosetFilter.ALL));
    }

    @Test
    void topsFilterReturnsOnlyTops() {
        assertEquals(List.of(hoodie), itemsFor(BrowseClosetFilter.TOPS));
    }

    @Test
    void bottomsFilterReturnsOnlyBottoms() {
        assertEquals(List.of(jeans), itemsFor(BrowseClosetFilter.BOTTOMS));
    }

    private List<ClothingItem> itemsFor(BrowseClosetFilter filter) {
        AtomicReference<List<ClothingItem>> presentedItems = new AtomicReference<>();

        BrowseClosetInteractor interactor = new BrowseClosetInteractor(
                () -> List.of(hoodie, jeans),
                outputData -> presentedItems.set(outputData.getItems())
        );

        interactor.execute(new BrowseClosetInputData(filter));
        return presentedItems.get();
    }
}