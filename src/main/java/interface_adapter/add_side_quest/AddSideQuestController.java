package interface_adapter.add_side_quest;

import entity.Location;
import use_case.add_side_quest.AddSideQuestInputBoundary;
import use_case.add_side_quest.AddSideQuestInputData;

import java.util.List;

/**
 * Takes what the user filled in on the Add Side Quest form and hands it to the interactor.
 */
public class AddSideQuestController {
    private final AddSideQuestInputBoundary interactor;

    /**
     * Makes the controller.
     *
     * @param interactor the add side quest use case
     */
    public AddSideQuestController(AddSideQuestInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Packs the form values into input data and runs the use case.
     * If the user hasn't clicked a spot on the map yet, just pass null for the latitude and longitude
     * and the interactor will complain about it.
     *
     * @param questDescription what the quest is
     * @param isIndoor "indoor", "outdoor" or "either"
     * @param budget the cost in CAD
     * @param expectedTime how long it takes, in minutes
     * @param latitude latitude of the spot picked on the map, or null if nothing's picked
     * @param longitude longitude of the spot picked on the map, or null if nothing's picked
     * @param interests the tags picked for the quest
     */
    public void execute(String questDescription, String isIndoor, double budget, double expectedTime,
                        Double latitude, Double longitude, List<String> interests) {
        Location location = null;
        if (latitude != null && longitude != null) {
            location = new Location(latitude, longitude);
        }
        interactor.execute(new AddSideQuestInputData(questDescription, isIndoor, budget, expectedTime,
                location, interests));
    }
}
