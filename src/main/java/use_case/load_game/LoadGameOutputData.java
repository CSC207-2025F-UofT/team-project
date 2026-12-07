package use_case.load_game;

import entity.GameStatus;

import java.util.List;

/**
 * @param forecast the saved week's weather in words, today first; empty
 *                 for a game saved before Story 9
 */
public record LoadGameOutputData(int day, int totalDays, int energy, int sanity,
                                 int academicSurvival, int money, int remainingTimeBlocks,
                                 GameStatus status, List<String> forecast) {
    public LoadGameOutputData {
        forecast = List.copyOf(forecast);
    }
}
