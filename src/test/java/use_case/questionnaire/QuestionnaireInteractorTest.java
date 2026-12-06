package use_case.questionnaire;

import entity.Category;
import entity.ClothingItem;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class QuestionnaireInteractorTest {
    private static class FakeCloset implements QuestionnaireDataAccessInterface {
        String username = "zahraa";
        String requestedUsername;
        List<ClothingItem> items = List.of();

        public String getCurrentUsername() { return username; }
        public List<ClothingItem> getAllItems(String username) {
            requestedUsername = username;
            return items;
        }
    }

    private static class FakePresenter implements QuestionnaireOutputBoundary {
        QuestionnaireOutputData output;
        String destination;
        public void presentOptions(QuestionnaireOutputData outputData) { output = outputData; }
        public void switchTo(String viewName) { destination = viewName; }
    }

    private final FakeCloset closet = new FakeCloset();
    private final FakePresenter presenter = new FakePresenter();
    private final QuestionnaireInteractor interactor = new QuestionnaireInteractor(closet, presenter);

    private ClothingItem item(String id, Category category, String color, String style) {
        return new ClothingItem(id, id, category, "Test", color, style, false, List.of(0), "test.png");
    }

    @Test
    void reloadSeparatesColorsAndRemovesDuplicates() {
        closet.items = List.of(
                item("1", Category.TOP, "Black", "Vintage"),
                item("2", Category.TOP, "Black", "Vintage"),
                item("3", Category.TOP, "Red", "Minimalist"),
                item("4", Category.BOTTOM, "Blue", "Streetwear"),
                item("5", Category.BOTTOM, "Blue", "Vintage"),
                item("6", Category.BOTTOM, "Black", "Vintage"));
        interactor.reloadOptions();
        assertEquals("zahraa", closet.requestedUsername);
        assertEquals(List.of("Black", "Red"), presenter.output.getAvailableTops());
        assertEquals(List.of("Blue", "Black"), presenter.output.getAvailableBottoms());
        assertEquals(List.of("Vintage", "Minimalist", "Streetwear"), presenter.output.getAvailableStyles());
    }

    @Test
    void emptyClosetProducesEmptyOptions() {
        interactor.reloadOptions();
        assertTrue(presenter.output.getAvailableTops().isEmpty());
        assertTrue(presenter.output.getAvailableBottoms().isEmpty());
        assertTrue(presenter.output.getAvailableStyles().isEmpty());
    }

    @Test
    void reloadUsesCurrentUserAndReplacesOldOptions() {
        closet.items = List.of(item("1", Category.TOP, "Red", "Vintage"));
        interactor.reloadOptions();
        closet.username = "anotherUser";
        closet.items = List.of(item("2", Category.BOTTOM, "Blue", "Minimalist"));
        interactor.reloadOptions();
        assertEquals("anotherUser", closet.requestedUsername);
        assertTrue(presenter.output.getAvailableTops().isEmpty());
        assertEquals(List.of("Blue"), presenter.output.getAvailableBottoms());
        assertEquals(List.of("Minimalist"), presenter.output.getAvailableStyles());
    }

    @Test
    void navigationIsPassedToPresenter() {
        interactor.switchTo("welcome");
        assertEquals("welcome", presenter.destination);
    }
}
