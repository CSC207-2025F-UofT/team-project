package view;

import interface_adapter.search_paper.SearchPaperState.PaperEntry;
import interface_adapter.search_paper.SearchPaperViewModel;
import org.junit.jupiter.api.Test;

import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SearchPaperSplitLayoutTest {

    private static final String LONG_AUTHORS = "Yun-Hee Choi, Hae Jung, Saundra Buys, Mary Daly, Esther John, "
            + "John Hopper, Irene Andrulis, Mary-Beth Terry, Laurent Briollais, Another Author, Yet Another Author";

    @Test
    void resultsColumnKeepsItsShareWhenWindowIsResizedWithLongDetails() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SearchPaperViewModel model = new SearchPaperViewModel();
            model.getState().setResults(List.of(new PaperEntry("", "A Competing Risks Model with Binary Time "
                    + "Varying Covariates for Estimation of Breast Cancer Risks in BRCA1 Families",
                    LONG_AUTHORS, "Abstract", List.of("BRCA1"), "http://arxiv.org/abs/2002.05249v2", "arXiv")));
            SearchPaperView view = new SearchPaperView(model);
            JSplitPane split = findSplitPane(view);
            assertNotNull(split);

            layout(view, 1020, 660);
            view.getResultsTable().setRowSelectionInterval(0, 0);
            // BasicSplitPaneUI only applies resizeWeight once the split pane has painted, as on screen.
            BufferedImage canvas = new BufferedImage(1020, 660, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = canvas.createGraphics();
            view.paint(g);
            g.dispose();
            layout(view, 1020, 660);
            double initialShare = share(split);

            for (int width : new int[] {800, 1400, 1020}) {
                layout(view, width, 660);
                assertEquals(initialShare, share(split), 0.03,
                        "results column share drifted at window width " + width);
            }
        });
    }

    private static double share(JSplitPane split) {
        return split.getDividerLocation() / (double) (split.getWidth() - split.getDividerSize());
    }

    private static void layout(Container root, int width, int height) {
        root.setSize(width, height);
        layoutTree(root);
        layoutTree(root);
    }

    private static void layoutTree(Component component) {
        if (component instanceof Container) {
            Container container = (Container) component;
            container.doLayout();
            for (Component child : container.getComponents()) {
                layoutTree(child);
            }
        }
    }

    private static JSplitPane findSplitPane(Component component) {
        if (component instanceof JSplitPane) {
            return (JSplitPane) component;
        }
        if (component instanceof Container) {
            Container container = (Container) component;
            for (Component child : container.getComponents()) {
                JSplitPane found = findSplitPane(child);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
