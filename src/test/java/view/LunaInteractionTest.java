package view;

import data_access.CompanionFileStore;
import interface_adapter.companion.CompanionController;
import interface_adapter.companion.CompanionPresenter;
import java.awt.Component;
import java.awt.Container;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.companion.CompanionService;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LunaInteractionTest {
    @TempDir Path directory;

    @Test
    void imageHasTransparentAndOpaquePixelsAndClickDoesNotAwardProgress() throws Exception {
        BufferedImage image = ImageIO.read(getClass().getResource("/art/luna.png"));
        assertTrue(image.getColorModel().hasAlpha());
        assertEquals(0, (image.getRGB(0, 0) >>> 24) & 255);
        assertTrue(((image.getRGB(image.getWidth() / 2, image.getHeight() / 2) >>> 24) & 255) > 240);
        CompanionService service = new CompanionService(
                new CompanionFileStore(directory.resolve("companion")), bound -> 0);
        CountDownLatch shown = new CountDownLatch(1);
        CompanionController controller = new CompanionController(service,
                new CompanionPresenter(model -> shown.countDown()));
        try {
            SwingUtilities.invokeAndWait(() -> {
                CompanionPanel panel = new CompanionPanel();
                panel.setController(controller);
                JButton luna = (JButton) find(panel, "luna-interact");
                assertNotNull(luna);
                assertTrue(luna.isFocusable());
                assertFalse(luna.isRequestFocusEnabled());
                assertFalse(luna.isFocusPainted());
                assertEquals(new Insets(0, 0, 3, 0), luna.getBorder().getBorderInsets(luna));
                assertEquals("Interact with Luna", luna.getAccessibleContext().getAccessibleName());
                assertNotNull(find(panel, "luna-dialogue"));
                luna.doClick(0);
                assertFalse(luna.isBorderPainted());
            });
            assertTrue(shown.await(5, TimeUnit.SECONDS));
            assertEquals(0, service.getState().getProgress());
            assertTrue(service.getState().getProcessedIds().isEmpty());
        } finally {
            controller.close();
        }
    }

    private static Component find(Container parent, String name) {
        for (Component child : parent.getComponents()) {
            if (name.equals(child.getName())) {
                return child;
            }
            if (child instanceof Container) {
                Component result = find((Container) child, name);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }
}
