import entity.Category;
import entity.ClothingItem;
import org.junit.jupiter.api.Test;
import use_case.view_closet.ClosetItemData;
import use_case.view_closet.ViewClosetFilter;
import use_case.view_closet.ViewClosetInputData;
import use_case.view_closet.ViewClosetInteractor;
import use_case.view_closet.ViewClosetOutputData;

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
        final ViewClosetOutputData output = run(ViewClosetFilter.ALL);
        assertEquals(List.of("Hoodie", "Jeans"), namesOf(output));
    }

    @Test
    void topsFilterReturnsOnlyTops() {
        final ViewClosetOutputData output = run(ViewClosetFilter.TOPS);
        assertEquals(List.of("Hoodie"), namesOf(output));
    }

    @Test
    void bottomsFilterReturnsOnlyBottoms() {
        final ViewClosetOutputData output = run(ViewClosetFilter.BOTTOMS);
        assertEquals(List.of("Jeans"), namesOf(output));
    }

    @Test
    void countsIgnoreTheFilter() {
        final ViewClosetOutputData output = run(ViewClosetFilter.TOPS);
        assertEquals(2, output.getTotalCount());
        assertEquals(1, output.getTopCount());
        assertEquals(1, output.getBottomCount());
    }

    @Test
    void itemFieldsAreCopiedIntoPlainData() {
        final ClosetItemData data = run(ViewClosetFilter.TOPS).getItems().get(0);
        assertEquals("Hoodie", data.getName());
        assertEquals(Category.TOP.toString(), data.getCategory());
        assertEquals("Grey", data.getColor());
        assertEquals("", data.getImagePath());
    }

    private ViewClosetOutputData run(ViewClosetFilter filter) {
        final AtomicReference<ViewClosetOutputData> presented = new AtomicReference<>();

        final ViewClosetInteractor interactor = new ViewClosetInteractor(
                () -> List.of(hoodie, jeans),
                presented::set
        );

        interactor.execute(new ViewClosetInputData(filter));
        return presented.get();
    }

    private static List<String> namesOf(ViewClosetOutputData output) {
        return output.getItems().stream()
                .map(ClosetItemData::getName)
                .collect(Collectors.toList());
    }
}