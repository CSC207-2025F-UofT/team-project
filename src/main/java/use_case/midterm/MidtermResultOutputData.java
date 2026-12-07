package use_case.midterm;

import entity.GameStatus;

import java.util.List;

/**
 * How the midterm went, and what the game looks like afterwards.
 */
public class MidtermResultOutputData {

    private final int score;
    private final int wordCount;
    private final List<String> missedWords;
    private final String message;
    private final int energy;
    private final int sanity;
    private final int academicSurvival;
    private final int money;
    private final int day;
    private final int remainingTimeBlocks;
    private final GameStatus status;
    private final boolean dayEnded;

    /**
     * @param score       how many words the player got right
     * @param wordCount   how many words were on the paper
     * @param missedWords the words they did not get
     * @param message     what happened, in words (also what the transcript shows)
     * @param dayEnded    true if the midterm used the day's last time block
     */
    public MidtermResultOutputData(int score, int wordCount, List<String> missedWords, String message,
                                   int energy, int sanity, int academicSurvival, int money,
                                   int day, int remainingTimeBlocks, GameStatus status, boolean dayEnded) {
        this.score = score;
        this.wordCount = wordCount;
        this.missedWords = missedWords;
        this.message = message;
        this.energy = energy;
        this.sanity = sanity;
        this.academicSurvival = academicSurvival;
        this.money = money;
        this.day = day;
        this.remainingTimeBlocks = remainingTimeBlocks;
        this.status = status;
        this.dayEnded = dayEnded;
    }

    public int getScore() {
        return score;
    }

    public int getWordCount() {
        return wordCount;
    }

    public List<String> getMissedWords() {
        return missedWords;
    }

    public String getMessage() {
        return message;
    }

    public int getEnergy() {
        return energy;
    }

    public int getSanity() {
        return sanity;
    }

    public int getAcademicSurvival() {
        return academicSurvival;
    }

    public int getMoney() {
        return money;
    }

    public int getDay() {
        return day;
    }

    public int getRemainingTimeBlocks() {
        return remainingTimeBlocks;
    }

    public GameStatus getStatus() {
        return status;
    }

    public boolean isDayEnded() {
        return dayEnded;
    }

    /** True if the midterm was the last straw and the game is now lost (or won). */
    public boolean isGameOver() {
        return status == GameStatus.WON || status == GameStatus.LOST;
    }
}
