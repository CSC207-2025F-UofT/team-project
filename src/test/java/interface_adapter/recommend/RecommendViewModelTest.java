
package interface_adapter.recommend;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Covers RecommendViewModel and the RecommendState it holds. */
class RecommendViewModelTest {

    private QuestSummary summary(String name) {
        return new QuestSummary("id-" + name, name, "Under 10 min", "Free", 20, false);
    }

    @Test
    void newViewModelHasAnEmptyState() {
        RecommendState state = new RecommendViewModel().getState();

        assertTrue(state.getQuestSummaries().isEmpty());
        assertEquals("", state.getErrorMessage());
    }

    @Test
    void setStateReplacesTheState() {
        RecommendViewModel viewModel = new RecommendViewModel();
        RecommendState replacement = new RecommendState();

        viewModel.setState(replacement);

        assertSame(replacement, viewModel.getState());
    }

    @Test
    void firingNotifiesListenersWithTheStatePropertyAndCurrentState() {
        RecommendViewModel viewModel = new RecommendViewModel();
        List<String> names = new ArrayList<>();
        List<Object> states = new ArrayList<>();
        viewModel.addPropertyChangeListener(event -> {
            names.add(event.getPropertyName());
            states.add(event.getNewValue());
        });

        viewModel.firePropertyChanged();

        assertEquals(List.of(RecommendViewModel.STATE_PROPERTY), names);
        assertSame(viewModel.getState(), states.get(0));
    }

    @Test
    void viewNamesAreDistinct() {
        assertEquals("questionnaire", RecommendViewModel.QUESTIONNAIRE_VIEW);
        assertEquals("recommendation", RecommendViewModel.RECOMMENDATION_VIEW);
    }

    @Test
    void stateStoresTheErrorMessage() {
        RecommendState state = new RecommendState();

        state.setErrorMessage("Please answer all questions.");

        assertEquals("Please answer all questions.", state.getErrorMessage());
    }

    @Test
    void stateCopiesTheSummaryList() {
        RecommendState state = new RecommendState();
        List<QuestSummary> source = new ArrayList<>(List.of(summary("A")));
        state.setQuestSummaries(source);

        source.add(summary("B"));

        assertEquals(1, state.getQuestSummaries().size());
    }

    @Test
    void summariesReturnedByTheStateCannotBeModified() {
        RecommendState state = new RecommendState();
        state.setQuestSummaries(List.of(summary("A")));

        assertThrows(UnsupportedOperationException.class,
                () -> state.getQuestSummaries().add(summary("B")));
    }
}
