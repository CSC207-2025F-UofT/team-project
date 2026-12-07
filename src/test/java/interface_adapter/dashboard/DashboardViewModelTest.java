package interface_adapter.dashboard;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DashboardViewModelTest {

    @Test
    void tellsListenersWhenStateChanges() {
        DashboardViewModel viewModel = new DashboardViewModel();
        List<Object> received = new ArrayList<>();
        viewModel.addPropertyChangeListener(event -> {
            assertEquals(DashboardViewModel.STATE_PROPERTY, event.getPropertyName());
            received.add(event.getNewValue());
        });

        DashboardState newState = new DashboardState();
        viewModel.setState(newState);
        viewModel.firePropertyChanged();

        assertEquals(List.of(newState), received);
        assertSame(newState, viewModel.getState());
    }
}
