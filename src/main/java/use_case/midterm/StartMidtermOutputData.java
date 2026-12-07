package use_case.midterm;

import java.util.List;

/**
 * The paper the player was just handed.
 */
public class StartMidtermOutputData {

    private final List<String> words;
    private final int secondsToMemorize;
    private final List<String> cheatSheetWords;

    /**
     * @param words             the words to memorise
     * @param secondsToMemorize how long they stay on screen
     * @param cheatSheetWords   the words that stay visible while answering
     *                          because the player has a Cheat Sheet; empty
     *                          if they do not have one
     */
    public StartMidtermOutputData(List<String> words, int secondsToMemorize,
                                  List<String> cheatSheetWords) {
        this.words = words;
        this.secondsToMemorize = secondsToMemorize;
        this.cheatSheetWords = cheatSheetWords;
    }

    public List<String> getWords() {
        return words;
    }

    public int getSecondsToMemorize() {
        return secondsToMemorize;
    }

    public List<String> getCheatSheetWords() {
        return cheatSheetWords;
    }
}
