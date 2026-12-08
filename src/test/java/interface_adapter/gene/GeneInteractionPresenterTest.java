package interface_adapter.gene;

import entity.Gene;
import entity.GeneInteraction;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.gene.GeneInteractionOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GeneInteractionPresenterTest {

    private GeneInteractionViewModel viewModel;
    private GeneInteractionPresenter presenter;

    private GeneInteraction interaction;
    private List<String> events;

    @BeforeEach
    void setUp() {
        viewModel = new GeneInteractionViewModel();
        presenter = new GeneInteractionPresenter(viewModel);

        events = new ArrayList<>();

        viewModel.addPropertyChangeListener(
                event -> events.add(event.getPropertyName()));

        Gene left = new Gene("MDM2", null);
        Gene right = new Gene("TP53", null);

        interaction = new GeneInteraction(
                left, right, "inhibits", true, null);
    }

    @Test
    void testSuccessView() {

        GeneInteractionOutputData outputData =
                new GeneInteractionOutputData(
                        List.of(interaction),
                        "Interaction added successfully.",
                        true);

        presenter.prepareSuccessView(outputData);

        GeneInteractionState state = viewModel.getState();

        assertEquals(1, state.getInteractions().size());

        assertEquals("inhibits",
                state.getInteractions().get(0)
                        .getRelationshipName());

        assertEquals("Interaction added successfully.",
                state.getMessage());

        assertEquals("", state.getErrorMessage());

        assertEquals(List.of(
                        GeneInteractionViewModel.STATE_PROPERTY,
                        GeneInteractionViewModel.INTERACTION_DATA_CHANGED),
                events);
    }

    @Test
    void testReadOnlyNotification() {

        GeneInteractionOutputData outputData =
                new GeneInteractionOutputData(
                        List.of(interaction), "", false);

        presenter.prepareSuccessView(outputData);

        assertEquals(
                List.of(GeneInteractionViewModel.STATE_PROPERTY),
                events);
    }

    @Test
    void testFailViewPreservesInteractions() {

        presenter.prepareSuccessView(
                new GeneInteractionOutputData(
                        List.of(interaction), "", false));

        events.clear();

        presenter.prepareFailView("Interaction not found.");

        GeneInteractionState state = viewModel.getState();

        assertEquals(1, state.getInteractions().size());

        assertEquals("Interaction not found.",
                state.getErrorMessage());

        assertEquals("", state.getMessage());

        assertEquals(
                List.of(GeneInteractionViewModel.STATE_PROPERTY),
                events);
    }

    @Test
    void testRemoveListener() {
        List<String> receivedEvents = new ArrayList<>();

        PropertyChangeListener listener =
                event -> receivedEvents.add(event.getPropertyName());

        viewModel.addPropertyChangeListener(listener);
        viewModel.firePropertyChanged();

        assertEquals(1, receivedEvents.size());

        viewModel.removePropertyChangeListener(listener);
        viewModel.firePropertyChanged();

        assertEquals(1, receivedEvents.size());
    }
}