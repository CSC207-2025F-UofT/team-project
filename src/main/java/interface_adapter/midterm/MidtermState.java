package interface_adapter.midterm;

import java.util.ArrayList;
import java.util.List;

/**
 * What the midterm screen shows: the paper the player was handed and,
 * once it has been marked, how it went.
 *
 * Mutable on purpose (like the other state classes): the presenter fills
 * it in and the view reads it.
 */
public class MidtermState {

    private List<String> words = new ArrayList<String>();
    private int secondsToMemorize = 0;
    private List<String> cheatSheetWords = new ArrayList<String>();
    private boolean finished = false;
    private String resultMessage = "";

    public List<String> getWords() {
        return words;
    }

    public void setWords(List<String> words) {
        this.words = words;
    }

    public int getSecondsToMemorize() {
        return secondsToMemorize;
    }

    public void setSecondsToMemorize(int secondsToMemorize) {
        this.secondsToMemorize = secondsToMemorize;
    }

    /** The words that stay visible while answering. Empty without a Cheat Sheet. */
    public List<String> getCheatSheetWords() {
        return cheatSheetWords;
    }

    public void setCheatSheetWords(List<String> cheatSheetWords) {
        this.cheatSheetWords = cheatSheetWords;
    }

    /** True once the paper has been marked and only the result is left to read. */
    public boolean isFinished() {
        return finished;
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    public String getResultMessage() {
        return resultMessage;
    }

    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }
}
