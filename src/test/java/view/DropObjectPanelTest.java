package view;

import data_access.InMemorySceneDataAccess;
import entity.Ball;
import entity.BallFactory;
import entity.Scene;
import entity.Terrain;
import interface_adapter.drop_object.DropObjectController;
import interface_adapter.drop_object.DropObjectPresenter;
import interface_adapter.drop_object.DropObjectViewModel;
import interface_adapter.simulation.SimulationState;
import interface_adapter.simulation.SimulationViewModel;
import org.junit.jupiter.api.Test;
import use_case.drop_object.DropObjectInteractor;
import use_case.scene.SceneViewData;

import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseEvent;
import java.util.ArrayDeque;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DropObjectPanelTest {
    @Test
    void clickingTheMapDropsTheSelectedBallIntoTheCurrentScene() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Scene empty = new Scene();
            InMemorySceneDataAccess scenes = new InMemorySceneDataAccess(empty);
            SimulationViewModel simulation = new SimulationViewModel(SimulationState.from(SceneViewData.from(empty), ""));
            DropObjectViewModel drop = new DropObjectViewModel();
            DropObjectController controller = new DropObjectController(new DropObjectInteractor(
                    new BallFactory(), new DropObjectPresenter(drop, simulation), scenes));
            DropObjectPanel panel = new DropObjectPanel(controller, drop);
            simulation.setListener((state, camera) -> panel.setSimulationState(state));

            JPanel map = findControl(panel, JPanel.class, "Drop location");
            map.setSize(201, 201);
            JSlider height = findControl(panel, JSlider.class, "Drop height");
            assertFalse(height.isEnabled());
            click(map, MouseEvent.BUTTON1, 100, 100);
            assertTrue(empty.getBalls().isEmpty());

            Terrain terrain = new Terrain("Wide slope", 2, new double[][] {{1, 2, 3, 4}, {2, 3, 4, 5}});
            Scene scene = new Scene(terrain);
            scenes.replaceCurrentScene(scene);
            simulation.setState(SimulationState.from(SceneViewData.from(scene), ""));
            JList<?> presets = findControl(panel, JList.class, null);
            presets.setSelectedValue("Beach ball", true);
            findControl(panel, JSlider.class, "Drop speed").setValue(7);
            assertTrue(height.isEnabled());
            assertEquals(2, height.getValue());
            height.setValue(8);

            click(map, MouseEvent.BUTTON1, 100, 1);
            click(map, MouseEvent.BUTTON3, 100, 100);
            assertTrue(scene.getBalls().isEmpty());

            click(map, MouseEvent.BUTTON1, 100, 100);
            assertEquals(1, scene.getBalls().size());
            Ball ball = scene.getBalls().get(0);
            assertEquals("Beach ball", ball.getPreset().getName());
            assertEquals(-7.0, ball.getVelocity().getZ());
            assertEquals(3.0, ball.getPosition().getX(), 0.05);
            assertEquals(1.0, ball.getPosition().getY(), 0.05);
            double ground = terrain.heightAt(ball.getPosition().getX(), ball.getPosition().getY());
            assertEquals(ground + ball.getPreset().getRadius() + 8, ball.getPosition().getZ(), 1e-9);
            assertEquals(1, simulation.getState().getBalls().size());
            assertTrue(drop.wasLastDropSuccessful());

            height.setValue(0);
            click(map, MouseEvent.BUTTON1, 100, 100);
            Ball second = scene.getBalls().get(1);
            assertEquals(ground + second.getPreset().getRadius(), second.getPosition().getZ(), 1e-9);
            assertEquals(8, ball.getPosition().getZ() - second.getPosition().getZ(), 1e-9);
        });
    }

    private static void click(JPanel map, int button, int x, int y) {
        map.dispatchEvent(new MouseEvent(map, MouseEvent.MOUSE_CLICKED, 0, 0, x, y, 1, false, button));
    }

    private static <T extends JComponent> T findControl(Container root, Class<T> type, String name) {
        ArrayDeque<Component> components = new ArrayDeque<>();
        components.add(root);
        while (!components.isEmpty()) {
            Component component = components.remove();
            if (type.isInstance(component)
                    && (name == null || name.equals(component.getAccessibleContext().getAccessibleName()))) {
                return type.cast(component);
            }
            if (component instanceof Container container) {
                Collections.addAll(components, container.getComponents());
            }
        }
        throw new AssertionError("Missing " + type.getSimpleName() + " " + name);
    }
}
