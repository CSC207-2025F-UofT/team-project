package interface_adapter.questionnaire;

import interface_adapter.ViewManagerModel;
import interface_adapter.ViewNames;
import org.junit.jupiter.api.Test;
import use_case.questionnaire.QuestionnaireOutputData;
import java.util.List;
import java.beans.PropertyChangeEvent;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

class QuestionnairePresenterTest {
    private final QuestionnaireViewModel model = new QuestionnaireViewModel();
    private final ViewManagerModel manager = new ViewManagerModel();
    private final QuestionnairePresenter presenter = new QuestionnairePresenter(model, manager);

    @Test
    void initialStateHasNoOptions() {
        assertEquals(ViewNames.QUESTIONNAIRE, model.getViewName());
        assertTrue(model.getState().getAvailableTops().isEmpty());
        assertTrue(model.getState().getAvailableBottoms().isEmpty());
        assertTrue(model.getState().getAvailableStyles().isEmpty());
    }

    @Test
    void presenterUpdatesStateAndNotifiesView() {
        List<PropertyChangeEvent> events = new ArrayList<>();
        model.addPropertyChangeListener(events::add);
        presenter.presentOptions(new QuestionnaireOutputData(
                List.of("Black"), List.of("Blue"), List.of("Vintage")));
        assertEquals(List.of("Black"), model.getState().getAvailableTops());
        assertEquals(List.of("Blue"), model.getState().getAvailableBottoms());
        assertEquals(List.of("Vintage"), model.getState().getAvailableStyles());
        assertEquals(1, events.size());
        assertEquals("state", events.get(0).getPropertyName());
        assertSame(model.getState(), events.get(0).getNewValue());
    }

    @Test
    void presenterClearsPreviousOptions() {
        presenter.presentOptions(new QuestionnaireOutputData(List.of("Red"), List.of("Blue"), List.of("Vintage")));
        presenter.presentOptions(new QuestionnaireOutputData(List.of(), List.of(), List.of()));
        assertTrue(model.getState().getAvailableTops().isEmpty());
        assertTrue(model.getState().getAvailableBottoms().isEmpty());
        assertTrue(model.getState().getAvailableStyles().isEmpty());
    }

    @Test
    void presenterUpdatesNavigationAndNotifiesViewManager() {
        List<PropertyChangeEvent> events = new ArrayList<>();
        manager.addPropertyChangeListener(events::add);
        presenter.switchTo(ViewNames.CLOSET);
        assertEquals(ViewNames.CLOSET, manager.getState());
        assertEquals(1, events.size());
        assertEquals(ViewNames.CLOSET, events.get(0).getNewValue());
    }
}
