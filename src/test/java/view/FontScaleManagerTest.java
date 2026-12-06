package view;

import interface_adapter.comments.CommentsController;
import interface_adapter.comments.CommentsState;
import interface_adapter.comments.CommentsViewModel;
import interface_adapter.comments.PaperDetails;
import interface_adapter.search_paper.SearchPaperViewModel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenuBar;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListCellRenderer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FontScaleManagerTest {

    @Test
    void increaseDecreaseAndResetScaleEntireComponentTreeWithoutDrift() {
        JPanel root = new JPanel();
        JLabel header = new JLabel("Header");
        header.setFont(new Font("SansSerif", Font.BOLD, 20));

        JButton button = new JButton("Search");
        button.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JTable table = new JTable(new Object[][] {{"Row 1"}}, new Object[] {"Title"});
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setRowHeight(24);

        root.add(header);
        root.add(button);
        root.add(new JScrollPane(table));

        FontScaleManager manager = new FontScaleManager();
        JMenuBar menuBar = manager.createMenuBar(root);
        assertTrue(menuBar.getMenuCount() >= 1);

        try {
            // Increase once (100% -> 112.5%)
            manager.increaseFontSize(root);
            assertEquals(1.125, manager.getCurrentScale(), 1e-6);
            assertEquals(22.5f, header.getFont().getSize2D(), 0.01f);
            assertEquals(13.5f, button.getFont().getSize2D(), 0.01f);
            assertEquals(27, table.getRowHeight());

            // Clamp at MAX_SCALE
            for (int i = 0; i < 10; i++) {
                manager.increaseFontSize(root);
            }
            assertEquals(FontScaleManager.MAX_SCALE, manager.getCurrentScale(), 1e-6);
            assertFalse(manager.canIncrease());
            assertTrue(manager.canDecrease());

            // Clamp at MIN_SCALE
            for (int i = 0; i < 20; i++) {
                manager.decreaseFontSize(root);
            }
            assertEquals(FontScaleManager.MIN_SCALE, manager.getCurrentScale(), 1e-6);
            assertFalse(manager.canDecrease());
            assertTrue(manager.canIncrease());

            // Reset restores exact original sizes with zero rounding drift
            manager.resetDefaultFontSize(root);
            assertEquals(FontScaleManager.DEFAULT_SCALE, manager.getCurrentScale(), 1e-6);
            assertEquals(20.0f, header.getFont().getSize2D(), 0.01f);
            assertEquals(12.0f, button.getFont().getSize2D(), 0.01f);
            assertEquals(24, table.getRowHeight());
        } finally {
            manager.resetDefaultFontSize(root);
        }
    }

    @Test
    void newlyCreatedCheckBoxInheritsScaledLookAndFeelFontAndResetsTo100Percent() {
        FontScaleManager.installSystemLookAndFeel();

        JPanel root = new JPanel();
        JCheckBox existingCheckBox = new JCheckBox("BRCA1");
        float originalSize = existingCheckBox.getFont().getSize2D();
        root.add(existingCheckBox);

        FontScaleManager manager = new FontScaleManager();
        try {
            manager.setScale(1.5, root);
            float expectedScaledSize = originalSize * 1.5f;
            assertEquals(expectedScaledSize, existingCheckBox.getFont().getSize2D(), 0.05f);

            // Dynamically created control (e.g., gene checkbox in Organize Papers) must start scaled.
            JCheckBox createdAfterScale = new JCheckBox("TP53");
            assertEquals(expectedScaledSize, createdAfterScale.getFont().getSize2D(), 0.05f);
            root.add(createdAfterScale);

            // Resetting to 100% must restore both existing and newly created controls to original size.
            manager.resetDefaultFontSize(root);
            assertEquals(originalSize, existingCheckBox.getFont().getSize2D(), 0.05f);
            assertEquals(originalSize, createdAfterScale.getFont().getSize2D(), 0.05f);

            JCheckBox createdAfterReset = new JCheckBox("EGFR");
            assertEquals(originalSize, createdAfterReset.getFont().getSize2D(), 0.05f);
        } finally {
            manager.resetDefaultFontSize(root);
        }
    }

    @Test
    void searchScreenReachesSameSizesWhetherZoomIsSetBeforeOrAfterItIsCreated() {
        FontScaleManager.installSystemLookAndFeel();
        FontScaleManager manager = new FontScaleManager();
        try {
            // Path 1: build the screen, then zoom (what happens when the user zooms on an open screen).
            SearchPaperView createdFirst = new SearchPaperView(new SearchPaperViewModel());
            JLabel titleFirst = findLabel(createdFirst, SearchPaperViewModel.TITLE_LABEL);
            JLabel sourceFirst = findLabel(createdFirst, "Source: ");
            JTable tableFirst = createdFirst.getResultsTable();
            assertEquals(20f, titleFirst.getFont().getSize2D(), 0.05f);
            assertEquals(28, tableFirst.getRowHeight());
            float sourceBaseSize = sourceFirst.getFont().getSize2D();

            manager.setScale(1.5, createdFirst);
            assertEquals(30f, titleFirst.getFont().getSize2D(), 0.05f);
            assertEquals(42, tableFirst.getRowHeight());
            float sourceZoomedSize = sourceFirst.getFont().getSize2D();
            assertEquals(sourceBaseSize * 1.5f, sourceZoomedSize, 0.05f);

            manager.resetDefaultFontSize(createdFirst);
            assertEquals(20f, titleFirst.getFont().getSize2D(), 0.05f);
            assertEquals(28, tableFirst.getRowHeight());
            assertEquals(sourceBaseSize, sourceFirst.getFont().getSize2D(), 0.05f);

            // Path 2: zoom first, then build the screen (what happens after login while zoomed).
            manager.setScale(1.5, new JPanel());
            SearchPaperView createdAfter = new SearchPaperView(new SearchPaperViewModel());
            manager.applyCurrentScale(createdAfter);
            JLabel titleAfter = findLabel(createdAfter, SearchPaperViewModel.TITLE_LABEL);
            JLabel sourceAfter = findLabel(createdAfter, "Source: ");
            JTable tableAfter = createdAfter.getResultsTable();
            assertEquals(30f, titleAfter.getFont().getSize2D(), 0.05f);
            assertEquals(42, tableAfter.getRowHeight());
            assertEquals(sourceZoomedSize, sourceAfter.getFont().getSize2D(), 0.05f);

            manager.resetDefaultFontSize(createdAfter);
            assertEquals(20f, titleAfter.getFont().getSize2D(), 0.05f);
            assertEquals(28, tableAfter.getRowHeight());
            assertEquals(sourceBaseSize, sourceAfter.getFont().getSize2D(), 0.05f);
        } finally {
            manager.resetDefaultFontSize(new JPanel());
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void commentsViewPreservesExactZoomedFontSizeAndResetsCleanly() {
        FontScaleManager.installSystemLookAndFeel();
        FontScaleManager manager = new FontScaleManager();
        try {
            CommentsController noopController = new CommentsController(
                    input -> {
                    }, input -> {
            }, input -> {
            }, input -> {
            });
            PaperDetails paper = new PaperDetails("https://example.org/p1", "Sample Paper", "Abstract text");

            CommentsView baselineView = new CommentsView(new CommentsViewModel(), noopController, paper, msg -> true);
            JList<CommentsState.Entry> baselineList =
                    (JList<CommentsState.Entry>) findByName(baselineView, "comments.list");
            JTextArea baselineEditor = (JTextArea) findByName(baselineView, "comments.text");
            float baseListSize = baselineList.getFont().getSize2D();
            float baseEditorSize = baselineEditor.getFont().getSize2D();

            // Zoom to 150% first, then create CommentsView (as happens when opening Comments while zoomed).
            manager.setScale(1.5, new JPanel());
            CommentsView zoomedView = new CommentsView(new CommentsViewModel(), noopController, paper, msg -> true);
            manager.applyCurrentScale(zoomedView);

            JList<CommentsState.Entry> zoomedList =
                    (JList<CommentsState.Entry>) findByName(zoomedView, "comments.list");
            JTextArea zoomedEditor = (JTextArea) findByName(zoomedView, "comments.text");
            assertEquals(baseListSize * 1.5f, zoomedList.getFont().getSize2D(), 0.05f);
            assertEquals(baseEditorSize * 1.5f, zoomedEditor.getFont().getSize2D(), 0.05f);

            ListCellRenderer<? super CommentsState.Entry> renderer = zoomedList.getCellRenderer();
            CommentsState.Entry sampleEntry = new CommentsState.Entry("1", "Alice", "Note", true, "Alice: Note");
            Component renderedCell = renderer.getListCellRendererComponent(zoomedList, sampleEntry, 0, false, false);
            assertEquals(baseListSize * 1.5f, renderedCell.getFont().getSize2D(), 0.05f);

            // Reset back to 100% must restore exact original sizes.
            manager.resetDefaultFontSize(zoomedView);
            assertEquals(baseListSize, zoomedList.getFont().getSize2D(), 0.05f);
            assertEquals(baseEditorSize, zoomedEditor.getFont().getSize2D(), 0.05f);
            Component resetCell = renderer.getListCellRendererComponent(zoomedList, sampleEntry, 0, false, false);
            assertEquals(baseListSize, resetCell.getFont().getSize2D(), 0.05f);
        } finally {
            manager.resetDefaultFontSize(new JPanel());
        }
    }

    private static Component findByName(Container root, String name) {
        for (Component child : root.getComponents()) {
            if (name.equals(child.getName())) {
                return child;
            }
            if (child instanceof Container) {
                Component found = findByName((Container) child, name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static JLabel findLabel(Container root, String text) {
        for (Component child : root.getComponents()) {
            if (child instanceof JLabel && text.equals(((JLabel) child).getText())) {
                return (JLabel) child;
            }
            if (child instanceof Container) {
                JLabel found = findLabel((Container) child, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
