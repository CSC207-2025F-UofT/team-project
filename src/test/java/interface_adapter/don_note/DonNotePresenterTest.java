package interface_adapter.don_note;

import org.junit.jupiter.api.Test;
import use_case.don_note.DonNoteOutputData;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DonNotePresenterTest {

    @Test
    void theNoteGoesIntoTheViewModelAndTheScreenIsTold() {
        DonNoteViewModel viewModel = new DonNoteViewModel();
        final List<String> events = new ArrayList<String>();
        viewModel.addPropertyChangeListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                events.add(evt.getPropertyName());
            }
        });
        DonNotePresenter presenter = new DonNotePresenter(viewModel);

        presenter.prepareNoteView(new DonNoteOutputData("You look wiped.", true));

        assertEquals("You look wiped.", viewModel.getState().getText());
        assertTrue(viewModel.getState().isWorried());
        assertEquals(1, events.size());
    }

    @Test
    void aNewNoteReplacesTheOldOne() {
        DonNoteViewModel viewModel = new DonNoteViewModel();
        DonNotePresenter presenter = new DonNotePresenter(viewModel);
        presenter.prepareNoteView(new DonNoteOutputData("You look wiped.", true));

        presenter.prepareNoteView(new DonNoteOutputData("", false));

        assertEquals("", viewModel.getState().getText());
        assertFalse(viewModel.getState().isWorried());
    }
}
