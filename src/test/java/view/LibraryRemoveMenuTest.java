package view;

import data_access.InMemoryPaperLibraryDataAccess;
import entity.PaperLibrary;
import interface_adapter.remove_paper.RemovePaperController;
import interface_adapter.remove_paper.RemovePaperPresenter;
import interface_adapter.remove_paper.RemovePaperViewModel;
import interface_adapter.view_saved_papers.ViewSavedPapersController;
import interface_adapter.view_saved_papers.ViewSavedPapersPresenter;
import interface_adapter.view_saved_papers.ViewSavedPapersViewModel;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import use_case.remove_paper.RemovePaperInteractor;
import use_case.view_saved_papers.ViewSavedPapersInteractor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryRemoveMenuTest {
    static class TestView extends ViewSavedPapersView {
        JPopupMenu menu;
        String message;

        TestView(ViewSavedPapersViewModel model) {
            super(model);
        }

        @Override
        protected void showPaperMenu(JPopupMenu menu, int x, int y) {
            this.menu = menu;
        }

        @Override
        protected void showRemoveMessage(String message) {
            this.message = message;
        }

        void click(int y, boolean popup) {
            click(y, popup, popup ? MouseEvent.BUTTON3 : MouseEvent.BUTTON1, 0);
        }

        void click(int y, boolean popup, int button, int modifiers) {
            JList<?> list = find(this, JList.class, null);
            list.setSize(500, 300);
            list.setFixedCellHeight(24);
            MouseEvent e = new MouseEvent(list, MouseEvent.MOUSE_PRESSED,
                    System.currentTimeMillis(), modifiers, 5, y, 1, popup, button);
            for (MouseListener listener : list.getMouseListeners()) {
                if (listener.getClass().getName().startsWith("view.ViewSavedPapersView$")) {
                    listener.mousePressed(e);
                }
            }
        }

        void remove() {
            ((JMenuItem) menu.getComponent(0)).doClick();
        }
    }

    static class Fixture {
        final InMemoryPaperLibraryDataAccess dao = new InMemoryPaperLibraryDataAccess();
        final PaperLibrary library = new PaperLibrary();
        final ViewSavedPapersViewModel model = new ViewSavedPapersViewModel();
        final TestView view = new TestView(model);

        Fixture() {
            library.savePaper("https://example.org/a");
            library.savePaper("https://example.org/b");
            dao.saveLibrary("alice", library);
            ViewSavedPapersController controller = new ViewSavedPapersController(
                    new ViewSavedPapersInteractor(dao, new ViewSavedPapersPresenter(model), "alice"));
            view.setViewSavedPapersController(controller);
            RemovePaperViewModel remove = new RemovePaperViewModel();
            view.connectRemovePaper(new RemovePaperController(new RemovePaperInteractor(
                    dao, new RemovePaperPresenter(remove), "alice")), remove);
            controller.execute();
        }
    }

    @Test
    void removesClickedUrlRefreshesCountAndReportsStaleRemoval() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture f = new Fixture();
            f.view.click(29, true);
            assertEquals("Remove Paper", ((JMenuItem) f.view.menu.getComponent(0)).getText());
            assertEquals(2, f.library.getSavedUrls().size());
            find(f.view, JList.class, null).setSelectedIndex(0);
            f.view.remove();
            assertEquals(List.of("https://example.org/a"), f.library.getSavedUrls());
            assertEquals(f.library.getSavedUrls(), f.model.getState().getSavedUrls());
            assertNotNull(find(f.view, JLabel.class, "Saved papers: 1"));
            assertEquals("Paper removed successfully.", f.view.message);
            f.view.remove();
            assertEquals("This paper is not in your library.", f.view.message);
            f.view.click(5, true);
            f.view.remove();
            assertTrue(f.model.getState().getSavedUrls().isEmpty());
            assertNotNull(find(f.view, JLabel.class, "Saved papers: 0"));
            assertFalse(find(f.view, JButton.class, "Open Paper").isEnabled());
        });
    }
    @Test
    void deleteButtonRemovesSelectionAndDisablesWithoutSelection() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture f = new Fixture();
            JButton delete = find(f.view, JButton.class, "Delete");
            assertFalse(delete.isEnabled());
            JList<?> list = find(f.view, JList.class, null);
            list.setSelectedIndex(1);
            assertTrue(delete.isEnabled());
            delete.doClick();
            assertEquals(List.of("https://example.org/a"), f.library.getSavedUrls());
            assertEquals(f.library.getSavedUrls(), f.model.getState().getSavedUrls());
            assertEquals("Paper removed successfully.", f.view.message);
            assertFalse(delete.isEnabled());
            list.setSelectedIndex(0);
            delete.doClick();
            assertTrue(f.library.getSavedUrls().isEmpty());
            assertNotNull(find(f.view, JLabel.class, "Saved papers: 0"));
            assertFalse(delete.isEnabled());
        });
    }

    @Test
    void leftClickAndBlankSpaceDoNotOpenRemovalMenu() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture f = new Fixture();
            f.view.click(5, false);
            assertNull(f.view.menu);
            f.view.click(200, true);
            assertNull(f.view.menu);
            assertEquals(2, f.library.getSavedUrls().size());
        });
    }

    @Test
    void rightClickAndControlClickOpenMenuWithoutNativePopupFlag() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture f = new Fixture();
            f.view.click(5, false, MouseEvent.BUTTON3, 0);
            assertNotNull(f.view.menu);
            f.view.menu = null;
            f.view.click(29, false, MouseEvent.BUTTON1, InputEvent.CTRL_DOWN_MASK);
            assertNotNull(f.view.menu);
            f.view.remove();
            assertEquals(List.of("https://example.org/a"), f.library.getSavedUrls());
        });
    }

    @Test
    void failureLeavesListIntactAndShowsMessage() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture f = new Fixture();
            f.view.connectRemovePaper(new RemovePaperController(new RemovePaperInteractor(
                    f.dao, new RemovePaperPresenter(new RemovePaperViewModel()), "alice")) {
                @Override
                public void execute(String url) {
                    throw new IllegalStateException();
                }
            }, new RemovePaperViewModel());
            f.view.click(5, true);
            f.view.remove();
            assertTrue(f.view.message.startsWith("Remove failed"));
            assertEquals(2, f.model.getState().getSavedUrls().size());
        });
    }

    private static <T extends Component> T find(Container parent, Class<T> type, String text) {
        for (Component c : parent.getComponents()) {
            String label = c instanceof JLabel ? ((JLabel) c).getText()
                    : c instanceof JButton ? ((JButton) c).getText() : null;
            if (type.isInstance(c) && (text == null || text.equals(label))) {
                return type.cast(c);
            }
            if (c instanceof Container) {
                T found = find((Container) c, type, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
