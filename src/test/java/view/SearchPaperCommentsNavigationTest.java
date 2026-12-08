package view;

import interface_adapter.search_paper.SearchPaperState;
import interface_adapter.search_paper.SearchPaperState.PaperEntry;
import interface_adapter.search_paper.SearchPaperViewModel;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchPaperCommentsNavigationTest {
    private PaperEntry paper(String title, String link, String gene) {
        return new PaperEntry("", title, "Author", "Abstract for " + title, List.of(gene), link, "Source");
    }

    private void show(SearchPaperViewModel model, List<PaperEntry> papers) {
        SearchPaperState state = new SearchPaperState();
        state.setResults(papers);
        model.setState(state);
        model.firePropertyChanged();
    }

    @Test
    void commentsNavigationRequiresAHandlerAndSelectedPaperWithLink() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SearchPaperViewModel model = new SearchPaperViewModel();
            SearchPaperView view = new SearchPaperView(model);
            JButton comments = (JButton) find(view, "search.comments");
            List<PaperEntry> opened = new ArrayList<>();
            PaperEntry linked = paper("Linked paper", "https://example.org/article/1", "A");
            PaperEntry withoutLink = paper("No link", "  ", "B");
            show(model, List.of(linked, withoutLink));
            assertFalse(comments.isEnabled());

            view.setCommentsNavigator(opened::add);
            assertTrue(comments.isVisible());
            assertTrue(comments.isEnabled());
            comments.doClick();
            assertEquals(List.of(linked), opened);

            view.getResultsTable().setRowSelectionInterval(1, 1);
            assertFalse(comments.isEnabled());
            comments.doClick();
            assertEquals(1, opened.size());

            view.getResultsTable().clearSelection();
            assertFalse(comments.isEnabled());
            view.getResultsTable().setRowSelectionInterval(0, 0);
            view.setCommentsNavigator(null);
            assertFalse(comments.isEnabled());
            assertFalse(comments.isVisible());
        });
    }

    @Test
    void filteringAndReplacingResultsNavigateToTheVisibleSelectedPaper() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SearchPaperViewModel model = new SearchPaperViewModel();
            SearchPaperView view = new SearchPaperView(model);
            List<PaperEntry> opened = new ArrayList<>();
            view.setCommentsNavigator(opened::add);
            JButton comments = (JButton) find(view, "search.comments");
            assertFalse(comments.isEnabled());
            PaperEntry first = paper("First", "https://example.org/first", "A");
            PaperEntry second = paper("Second", "https://example.org/second", "B");
            show(model, List.of(first, second));
            ((JComboBox<?>) find(view, "search.genes")).setSelectedItem("B (1)");
            assertEquals(1, view.getResultsTable().getRowCount());
            comments.doClick();
            assertSame(second, opened.get(0));

            PaperEntry replacement = paper("Replacement", "https://example.org/new", "C");
            show(model, List.of(replacement));
            comments.doClick();
            assertSame(replacement, opened.get(1));
            show(model, List.of());
            assertFalse(comments.isEnabled());
            comments.doClick();
            assertEquals(2, opened.size());
        });
    }

    private static Component find(Component component, String name) {
        if (name.equals(component.getName())) {
            return component;
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                Component found = find(child, name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
