package use_case.navigate;

import entity.GameStatus;

/**
 * Where the player arrived and their stats afterwards.
 *
 * @param energySpent what the walk cost; 0 if the player was already there
 */
public record NavigateOutputData(String locationId, String locationName, String description,
                                 int energySpent, int energy, int sanity, int academicSurvival,
                                 int money, GameStatus status) {
}
