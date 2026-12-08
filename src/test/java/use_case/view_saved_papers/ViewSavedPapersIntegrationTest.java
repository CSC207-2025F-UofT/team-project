package use_case.view_saved_papers;

import data_access.InMemoryPaperLibraryDataAccess;
import entity.PaperLibrary;
import interface_adapter.view_saved_papers.ViewSavedPapersController;
import interface_adapter.view_saved_papers.ViewSavedPapersPresenter;
import interface_adapter.view_saved_papers.ViewSavedPapersViewModel;
import java.awt.Component;
import java.awt.Container;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import view.ViewSavedPapersView;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewSavedPapersIntegrationTest {
    @Test
    void loadsOnlyCurrentUsersPapersAndRefreshesAfterRemoval() {
        InMemoryPaperLibraryDataAccess dao = new InMemoryPaperLibraryDataAccess();
        PaperLibrary library = new PaperLibrary();
        library.savePaper("https://example.org/paper");
        dao.saveLibrary("alice", library);
        PaperLibrary other = new PaperLibrary();
        other.savePaper("https://example.org/private");
        dao.saveLibrary("bob", other);
        ViewSavedPapersViewModel model = new ViewSavedPapersViewModel();
        ViewSavedPapersController controller = new ViewSavedPapersController(
                new ViewSavedPapersInteractor(dao, new ViewSavedPapersPresenter(model), "alice"));
        int[] notifications = {0};
        model.addListener(() -> notifications[0]++);
        controller.execute();
        assertEquals(List.of("https://example.org/paper"), model.getState().getSavedUrls());
        assertEquals("", model.getState().getMessage());
        library.removePaper("https://example.org/paper");
        dao.saveLibrary("alice", library);
        controller.execute();
        assertTrue(model.getState().getSavedUrls().isEmpty());
        assertEquals("No saved papers yet.", model.getState().getMessage());
        assertEquals(2, notifications[0]);
    }

    @Test
    void newUserHasAnEmptyLibrary() {
        ViewSavedPapersViewModel model = new ViewSavedPapersViewModel();
        new ViewSavedPapersInteractor(new InMemoryPaperLibraryDataAccess(),
                new ViewSavedPapersPresenter(model), "new-user").execute();
        assertTrue(model.getState().getSavedUrls().isEmpty());
        assertEquals("No saved papers yet.", model.getState().getMessage());
    }

    @Test
    void refreshUpdatesListAndClearsDeletedSelection() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            InMemoryPaperLibraryDataAccess dao = new InMemoryPaperLibraryDataAccess();
            PaperLibrary library = new PaperLibrary();
            dao.saveLibrary("alice", library);
            ViewSavedPapersViewModel model = new ViewSavedPapersViewModel();
            ViewSavedPapersView view = new ViewSavedPapersView(model);
            ViewSavedPapersController controller = new ViewSavedPapersController(
                    new ViewSavedPapersInteractor(dao, new ViewSavedPapersPresenter(model), "alice"));
            view.setViewSavedPapersController(controller);
            controller.execute();
            JList<?> list = find(view, JList.class, null);
            JButton open = find(view, JButton.class, "Open Paper");
            JButton refresh = find(view, JButton.class, "Refresh");
            assertEquals(0, list.getModel().getSize());
            assertFalse(open.isEnabled());
            library.savePaper("https://example.org/paper");
            refresh.doClick();
            assertEquals(1, list.getModel().getSize());
            list.setSelectedIndex(0);
            assertTrue(open.isEnabled());
            refresh.doClick();
            assertEquals("https://example.org/paper", list.getSelectedValue());
            library.removePaper("https://example.org/paper");
            refresh.doClick();
            assertEquals(0, list.getModel().getSize());
            assertFalse(open.isEnabled());
        });
    }

    private static <T extends Component> T find(Container parent, Class<T> type, String text) {
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)
                    && (text == null || child instanceof JButton
                    && text.equals(((JButton) child).getText()))) {
                return type.cast(child);
            }
            if (child instanceof Container) {
                T result = find((Container) child, type, text);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }
}
