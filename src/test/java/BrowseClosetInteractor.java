import entity.Category;
import entity.ClothingItem;
import org.junit.jupiter.api.Test;
import use_case.browse_closet.ClosetItemData;
import use_case.browse_closet.BrowseClosetFilter;
import use_case.browse_closet.BrowseClosetInputData;
import use_case.browse_closet.BrowseClosetInteractor;
import use_case.browse_closet.BrowseClosetOutputData;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for ViewClosetInteractor.
 */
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
        final BrowseClosetOutputData output = run(BrowseClosetFilter.ALL);
        assertEquals(List.of("Hoodie", "Jeans"), namesOf(output));
    }

    @Test
    void topsFilterReturnsOnlyTops() {
        final BrowseClosetOutputData output = run(BrowseClosetFilter.TOPS);
        assertEquals(List.of("Hoodie"), namesOf(output));
    }

    @Test
    void bottomsFilterReturnsOnlyBottoms() {
        final BrowseClosetOutputData output = run(BrowseClosetFilter.BOTTOMS);
        assertEquals(List.of("Jeans"), namesOf(output));
    }

    @Test
    void countsIgnoreTheFilter() {
        final BrowseClosetOutputData output = run(BrowseClosetFilter.TOPS);
        assertEquals(2, output.getTotalCount());
        assertEquals(1, output.getTopCount());
        assertEquals(1, output.getBottomCount());
    }

    @Test
    void itemFieldsAreCopiedIntoPlainData() {
        final ClosetItemData data = run(BrowseClosetFilter.TOPS).getItems().get(0);
        assertEquals("Hoodie", data.getName());
        assertEquals(Category.TOP.toString(), data.getCategory());
        assertEquals("Grey", data.getColor());
        assertEquals("", data.getImagePath());
    }

    private BrowseClosetOutputData run(BrowseClosetFilter filter) {
        final AtomicReference<BrowseClosetOutputData> presented = new AtomicReference<>();

        final BrowseClosetInteractor interactor = new BrowseClosetInteractor(
                () -> List.of(hoodie, jeans),
                presented::set
        );

        interactor.execute(new BrowseClosetInputData(filter));
        return presented.get();
    }

    private static List<String> namesOf(BrowseClosetOutputData output) {
        return output.getItems().stream()
                .map(ClosetItemData::getName)
                .collect(Collectors.toList());
    }
}