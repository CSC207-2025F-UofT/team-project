/**
 * Unit tests for ViewClosetInteractor.
 * TODO: for rie
 */

import entity.Category;
import entity.ClothingItem;
import org.junit.jupiter.api.Test;
import use_case.view_closet.ViewClosetFilter;
import use_case.view_closet.ViewClosetInputData;
import use_case.view_closet.ViewClosetInteractor;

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
        assertEquals(List.of(hoodie, jeans), itemsFor(ViewClosetFilter.ALL));
    }

    @Test
    void topsFilterReturnsOnlyTops() {
        assertEquals(List.of(hoodie), itemsFor(ViewClosetFilter.TOPS));
    }

    @Test
    void bottomsFilterReturnsOnlyBottoms() {
        assertEquals(List.of(jeans), itemsFor(ViewClosetFilter.BOTTOMS));
    }

    private List<ClothingItem> itemsFor(ViewClosetFilter filter) {
        AtomicReference<List<ClothingItem>> presentedItems = new AtomicReference<>();

        ViewClosetInteractor interactor = new ViewClosetInteractor(
                () -> List.of(hoodie, jeans),
                outputData -> presentedItems.set(outputData.getItems())
        );

        interactor.execute(new ViewClosetInputData(filter));
        return presentedItems.get();
    }
}