package interface_adapter.add_side_quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import entity.Location;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.add_side_quest.AddSideQuestInputData;

class AddSideQuestControllerTest {
    private AddSideQuestInputData received;
    private final AddSideQuestController controller = new AddSideQuestController(inputData -> received = inputData);

    @Test
    void passesTheFormValuesAlong() {
        controller.execute("Feed the ducks", "outdoor", 3.5, 20, 43.6629, -79.3957, List.of("nature", "park"));

        assertEquals("Feed the ducks", received.getQuestDescription());
        assertEquals("outdoor", received.getIsIndoor());
        assertEquals(3.5, received.getBudget());
        assertEquals(20, received.getExpectedTime());
        assertEquals(new Location(43.6629, -79.3957), received.getLocation());
        assertEquals(List.of("nature", "park"), received.getInterests());
    }

    @Test
    void noPinMeansNoLocation() {
        controller.execute("Feed the ducks", "outdoor", 0, 20, null, null, List.of("nature"));

        assertNull(received.getLocation());
    }
}
