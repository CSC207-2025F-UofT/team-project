package interface_adapter.gene;

import entity.Gene;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.gene.GeneOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GenePresenterTest {

    private GeneViewModel viewModel;
    private GenePresenter presenter;
    private List<String> events;

    @BeforeEach
    void setUp() {
        viewModel = new GeneViewModel();
        presenter = new GenePresenter(viewModel);
        events = new ArrayList<>();

        viewModel.addPropertyChangeListener(
                event -> events.add(event.getPropertyName()));
    }

    @Test
    void testSuccessView() {
        Gene gene = new Gene("TP53", null);

        GeneOutputData outputData = new GeneOutputData(
                List.of(gene), "Gene added successfully.", true);

        presenter.prepareSuccessView(outputData);

        GeneState state = viewModel.getState();

        assertEquals(1, state.getGenes().size());
        assertEquals("TP53", state.getGenes().get(0).getName());
        assertEquals("Gene added successfully.", state.getMessage());
        assertEquals("", state.getErrorMessage());

        assertEquals(List.of(
                GeneViewModel.STATE_PROPERTY,
                GeneViewModel.GENE_DATA_CHANGED), events);
    }

    @Test
    void testSearchNotification() {
        GeneOutputData outputData = new GeneOutputData(
                List.of(new Gene("TP53", null)), "", false);

        presenter.prepareSuccessView(outputData);

        assertEquals(1, viewModel.getState().getGenes().size());

        assertEquals(
                List.of(GeneViewModel.STATE_PROPERTY), events);
    }

    @Test
    void testFailViewPreservesGenes() {
        GeneOutputData outputData = new GeneOutputData(
                List.of(new Gene("TP53", null)), "", false);

        presenter.prepareSuccessView(outputData);
        events.clear();

        presenter.prepareFailView("Gene already exists.");

        GeneState state = viewModel.getState();

        assertEquals(1, state.getGenes().size());
        assertEquals("Gene already exists.",
                state.getErrorMessage());

        assertEquals("", state.getMessage());

        assertEquals(
                List.of(GeneViewModel.STATE_PROPERTY), events);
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