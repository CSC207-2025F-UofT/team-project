package use_case.navigate;

import entity.GameStatus;

/** Where the player arrived and their stats afterwards. */
public record NavigateOutputData(String locationId, String locationName, String description,
                                 int energySpent, int energy, int sanity, int academicSurvival,
                                 int money, GameStatus status) {
}
