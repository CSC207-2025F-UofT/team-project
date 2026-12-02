package view;

import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JMenuBar;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.Font;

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

        JTable table = new JTable(new Object[][]{{"Row 1"}}, new Object[]{"Title"});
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
}
