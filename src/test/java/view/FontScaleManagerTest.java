package view;

import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JMenuBar;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.LookAndFeel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Font;
import java.util.LinkedHashSet;
import java.util.Set;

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
    void controlsCreatedAfterScalingInheritScaleAndResetToDefault() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LookAndFeel originalLaf = UIManager.getLookAndFeel();
            Set<String> lafClasses = new LinkedHashSet<>();
            if (originalLaf != null) {
                lafClasses.add(originalLaf.getClass().getName());
            }
            lafClasses.add(UIManager.getCrossPlatformLookAndFeelClassName());
            lafClasses.add(UIManager.getSystemLookAndFeelClassName());

            try {
                for (String lafClass : lafClasses) {
                    try {
                        UIManager.setLookAndFeel(lafClass);
                    } catch (Exception ignored) {
                        continue;
                    }
                    assertCheckboxScalingAndReset();
                }
            } finally {
                if (originalLaf != null) {
                    try {
                        UIManager.setLookAndFeel(originalLaf);
                    } catch (Exception ignored) {
                        // Best-effort restore of the test JVM's original Look and Feel.
                    }
                }
            }
        });
    }

    private void assertCheckboxScalingAndReset() {
        JPanel root = new JPanel();
        JCheckBox existing = new JCheckBox("Existing Gene");
        root.add(existing);

        float baseSize = existing.getFont().getSize2D();
        float expectedScaled = Math.max(8f, (float) (baseSize * 1.5));

        FontScaleManager manager = new FontScaleManager();
        try {
            manager.setScale(1.5, root);
            assertEquals(expectedScaled, existing.getFont().getSize2D(), 0.01f);

            // A checkbox created on demand (e.g., Organize Papers gene list) should inherit 150%.
            JCheckBox createdAfter = new JCheckBox("BRCA1");
            assertEquals(expectedScaled, createdAfter.getFont().getSize2D(), 0.01f);
            root.add(createdAfter);

            // Re-applying current scale (e.g., on tab/session switch) must not double-scale it.
            manager.applyCurrentScale(root);
            assertEquals(expectedScaled, createdAfter.getFont().getSize2D(), 0.01f);

            // Another checkbox created after scaling and never explicitly re-scaled before reset.
            JCheckBox createdJustBeforeReset = new JCheckBox("TP53");
            assertEquals(expectedScaled, createdJustBeforeReset.getFont().getSize2D(), 0.01f);
            root.add(createdJustBeforeReset);

            // A style-only derived label created after scaling must not double-scale and must reset.
            JLabel boldLabel = new JLabel("Authors:");
            float labelBase = UIManager.getFont("Label.font") != null
                    ? (float) (boldLabel.getFont().getSize2D() / 1.5)
                    : boldLabel.getFont().getSize2D();
            boldLabel.setFont(boldLabel.getFont().deriveFont(Font.BOLD));
            root.add(boldLabel);
            manager.applyCurrentScale(root);
            assertEquals(Math.max(8f, (float) (labelBase * 1.5)), boldLabel.getFont().getSize2D(), 0.05f);

            // Resetting to 100% restores existing, dynamically created, and future controls.
            manager.resetDefaultFontSize(root);
            assertEquals(baseSize, existing.getFont().getSize2D(), 0.01f);
            assertEquals(baseSize, createdAfter.getFont().getSize2D(), 0.01f);
            assertEquals(baseSize, createdJustBeforeReset.getFont().getSize2D(), 0.01f);
            assertEquals(labelBase, boldLabel.getFont().getSize2D(), 0.05f);

            JCheckBox createdAfterReset = new JCheckBox("EGFR");
            assertEquals(baseSize, createdAfterReset.getFont().getSize2D(), 0.01f);
        } finally {
            manager.resetDefaultFontSize(root);
        }
    }
}
