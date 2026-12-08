package view;

import data_access.InMemoryPaperLibraryDataAccess;
import interface_adapter.save_paper.SavePaperController;
import interface_adapter.save_paper.SavePaperPresenter;
import interface_adapter.save_paper.SavePaperViewModel;
import interface_adapter.search_paper.SearchPaperState.PaperEntry;
import interface_adapter.search_paper.SearchPaperViewModel;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import use_case.save_paper.SavePaperInteractor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchPaperSaveTest {
    private static PaperEntry paper(String link) {
        return new PaperEntry("", link, "Author", "", List.of(), link, "Test");
    }

    private static class TestView extends SearchPaperView {
        JPopupMenu menu;
        String message;

        TestView(SearchPaperViewModel model) {
            super(model);
        }

        @Override
        protected void showPaperMenu(JPopupMenu value, int x, int y) {
            menu = value;
        }

        @Override
        protected void showSaveMessage(String value) {
            message = value;
        }

        void click(int row, boolean popup) {
            click(row, popup, popup ? MouseEvent.BUTTON3 : MouseEvent.BUTTON1, 0);
        }

        void click(int row, boolean popup, int button, int modifiers) {
            JTable table = getResultsTable();
            MouseEvent event = new MouseEvent(table, MouseEvent.MOUSE_PRESSED,
                    System.currentTimeMillis(), modifiers, 5, row * table.getRowHeight() + 5,
                    1, popup, button);
            for (MouseListener listener : table.getMouseListeners()) {
                // Invoke our popup listener without native JTable mouse handling in headless tests.
                if (listener.getClass().getName().startsWith("view.SearchPaperView$")) {
                    listener.mousePressed(event);
                }
            }
        }

        void save() {
            ((JMenuItem) menu.getComponent(0)).doClick();
        }
    }

    @Test
    void savesClickedPaperAndReportsDuplicateWithoutChangingSearchResults() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SearchPaperViewModel search = new SearchPaperViewModel();
            search.getState().setResults(List.of(paper("https://example.org/a"), paper("https://example.org/b")));
            TestView view = new TestView(search);
            InMemoryPaperLibraryDataAccess libraries = new InMemoryPaperLibraryDataAccess();
            SavePaperViewModel save = new SavePaperViewModel();
            view.connectSavePaper(new SavePaperController(new SavePaperInteractor(
                    libraries, new SavePaperPresenter(save), "alice")), save);
            view.click(0, false);
            assertNull(view.menu);
            view.click(1, true);
            assertEquals(1, view.getResultsTable().getSelectedRow());
            assertEquals("Save Paper", ((JMenuItem) view.menu.getComponent(0)).getText());
            assertTrue(libraries.loadLibrary("alice").getSavedUrls().isEmpty());
            view.getResultsTable().setRowSelectionInterval(0, 0);
            view.save();
            assertEquals(List.of("https://example.org/b"), libraries.loadLibrary("alice").getSavedUrls());
            assertTrue(view.message.contains("saved"));
            assertTrue(libraries.loadLibrary("bob").getSavedUrls().isEmpty());
            view.save();
            assertTrue(view.message.contains("already in your library"));
            assertEquals(1, libraries.loadLibrary("alice").getSavedUrls().size());
            assertEquals(2, view.getResultsTable().getRowCount());
        });
    }

    @Test
    void emptyLinkReportsFailureAndBlankSpaceOrLoadingDoesNotOpenMenu() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SearchPaperViewModel search = new SearchPaperViewModel();
            search.getState().setResults(List.of(paper("")));
            TestView view = new TestView(search);
            InMemoryPaperLibraryDataAccess libraries = new InMemoryPaperLibraryDataAccess();
            SavePaperViewModel save = new SavePaperViewModel();
            view.connectSavePaper(new SavePaperController(new SavePaperInteractor(
                    libraries, new SavePaperPresenter(save), "alice")), save);
            view.click(3, true);
            assertNull(view.menu);
            search.getState().setLoading(true);
            view.click(0, true);
            assertNull(view.menu);
            search.getState().setLoading(false);
            view.click(0, true);
            view.save();
            assertTrue(view.message.contains("no link"));
            assertTrue(libraries.loadLibrary("alice").getSavedUrls().isEmpty());
        });
    }

    @Test
    void saveButtonSavesSelectedPaperAndReportsDuplicate() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SearchPaperViewModel search = new SearchPaperViewModel();
            search.getState().setResults(List.of(paper("https://example.org/a"), paper("https://example.org/b")));
            TestView view = new TestView(search);
            JButton button = view.getSavePaperButton();
            assertEquals(SearchPaperViewModel.SAVE_PAPER_BUTTON_LABEL, button.getText());
            assertFalse(button.isEnabled(), "disabled until saving is connected");

            InMemoryPaperLibraryDataAccess libraries = new InMemoryPaperLibraryDataAccess();
            SavePaperViewModel save = new SavePaperViewModel();
            view.connectSavePaper(new SavePaperController(new SavePaperInteractor(
                    libraries, new SavePaperPresenter(save), "alice")), save);
            assertTrue(button.isEnabled());

            view.getResultsTable().setRowSelectionInterval(1, 1);
            button.doClick(0);
            assertEquals(List.of("https://example.org/b"), libraries.loadLibrary("alice").getSavedUrls());
            assertTrue(view.message.contains("saved"));

            button.doClick(0);
            assertTrue(view.message.contains("already in your library"));
            assertEquals(1, libraries.loadLibrary("alice").getSavedUrls().size());
        });
    }

    @Test
    void saveButtonIsDisabledWithoutSelectionLinkOrWhileLoading() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SearchPaperViewModel search = new SearchPaperViewModel();
            search.getState().setResults(List.of(paper("https://example.org/a"), paper("")));
            TestView view = new TestView(search);
            SavePaperViewModel save = new SavePaperViewModel();
            view.connectSavePaper(new SavePaperController(new SavePaperInteractor(
                    new InMemoryPaperLibraryDataAccess(), new SavePaperPresenter(save), "alice")), save);
            JButton button = view.getSavePaperButton();

            view.getResultsTable().setRowSelectionInterval(1, 1);
            assertFalse(button.isEnabled(), "paper without a link");
            view.getResultsTable().clearSelection();
            assertFalse(button.isEnabled(), "nothing selected");
            view.getResultsTable().setRowSelectionInterval(0, 0);
            assertTrue(button.isEnabled());

            search.getState().setLoading(true);
            search.firePropertyChanged();
            assertFalse(button.isEnabled(), "search in progress");
            search.getState().setLoading(false);
            search.firePropertyChanged();
            assertTrue(button.isEnabled());
        });
    }

    @Test
    void rightClickAndControlClickWorkWithoutNativePopupFlag() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SearchPaperViewModel search = new SearchPaperViewModel();
            search.getState().setResults(List.of(paper("https://example.org/a")));
            TestView view = new TestView(search);
            view.click(0, false, MouseEvent.BUTTON3, 0);
            assertNotNull(view.menu);
            view.menu = null;
            view.click(0, false, MouseEvent.BUTTON1, java.awt.event.InputEvent.CTRL_DOWN_MASK);
            assertNotNull(view.menu);
        });
    }

    @Test
    void allDetailActionsFitWhenThePanelIsNarrow() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            TestView view = new TestView(new SearchPaperViewModel());
            java.awt.Container actions = view.getSavePaperButton().getParent();
            for (java.awt.Component action : actions.getComponents()) {
                action.setFont(action.getFont().deriveFont(20f));
            }
            actions.setSize(380, actions.getPreferredSize().height);
            actions.doLayout();
            for (java.awt.Component action : actions.getComponents()) {
                assertTrue(action.getX() >= 0 && action.getY() >= 0);
                assertTrue(action.getX() + action.getWidth() <= actions.getWidth());
                assertTrue(action.getY() + action.getHeight() <= actions.getHeight(),
                        "action must remain within the footer: " + ((JButton) action).getText());
            }
        });
    }

    @Test
    void unexpectedSaveFailureIsDisplayed() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SearchPaperViewModel search = new SearchPaperViewModel();
            search.getState().setResults(List.of(paper("https://example.org/a")));
            TestView view = new TestView(search);
            view.connectSavePaper(new SavePaperController(input -> {
                throw new IllegalStateException("unavailable");
            }), new SavePaperViewModel());
            view.click(0, true);
            view.save();
            assertEquals("Save failed. Please try again.", view.message);
        });
    }
}
