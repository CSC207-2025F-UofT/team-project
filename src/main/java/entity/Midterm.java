package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One sitting of the Midterm from Hell: the words the player was shown
 * and the rules for marking what they typed back.
 *
 * The numbers of the challenge (how many words, how long to memorise
 * them, what each score is worth) all live here, so there is one place
 * to look when we want to tune it.
 */
public class Midterm {

    /** The name this challenge goes by when asking GameState how hard today is. */
    public static final String CHALLENGE_KIND = "midterm";

    /** How many words are on the paper. */
    public static final int WORD_COUNT = 8;
    /** Seconds to memorise the words on a normal day (difficulty 1.0). */
    public static final int BASE_SECONDS = 15;
    /** However bad the weather is, the player always gets at least this long. */
    public static final int MIN_SECONDS = 5;

    /** This many words or more is a great result. */
    public static final int GREAT_SCORE = 7;
    /** This many words or more is a pass. Anything less is a fail. */
    public static final int PASS_SCORE = 4;

    /** The item that helps here, and how many words it keeps on screen. */
    public static final String CHEAT_SHEET_ID = "cheat_sheet";
    public static final int CHEAT_SHEET_WORDS = 2;

    private final List<String> words;

    public Midterm(List<String> words) {
        // Copy the list so nobody can change the paper after it is handed out.
        this.words = new ArrayList<String>(words);
    }

    public List<String> getWords() {
        return Collections.unmodifiableList(words);
    }

    /**
     * How long the words stay on screen. A harder day (rain, snow) gives
     * less time and an easier day (clear) gives a little more.
     *
     * @param difficulty today's difficulty, where 1.0 is a normal day
     */
    public static int secondsToMemorize(double difficulty) {
        if (difficulty <= 0) {
            return BASE_SECONDS;
        }
        int seconds = (int) Math.round(BASE_SECONDS / difficulty);
        if (seconds < MIN_SECONDS) {
            return MIN_SECONDS;
        }
        return seconds;
    }

    /**
     * Counts how many of the paper's words the player got. The order
     * does not matter, capital letters do not matter, and typing the
     * same word twice only counts once.
     */
    public int countRecalled(List<String> answers) {
        int count = 0;
        for (int i = 0; i < words.size(); i++) {
            if (isAmong(words.get(i), answers)) {
                count = count + 1;
            }
        }
        return count;
    }

    /** The words the player did not get, in the order they were on the paper. */
    public List<String> getMissedWords(List<String> answers) {
        List<String> missed = new ArrayList<String>();
        for (int i = 0; i < words.size(); i++) {
            if (!isAmong(words.get(i), answers)) {
                missed.add(words.get(i));
            }
        }
        return missed;
    }

    private boolean isAmong(String word, List<String> answers) {
        for (int i = 0; i < answers.size(); i++) {
            String answer = answers.get(i);
            if (answer != null && answer.trim().equalsIgnoreCase(word)) {
                return true;
            }
        }
        return false;
    }

    /**
     * What a score does to the player's stats:
     * a great result is Academic +15 and Sanity +5, a pass is Academic +5,
     * and a fail is Academic -10 and Sanity -10.
     */
    public static StatEffects effectsFor(int score) {
        if (score >= GREAT_SCORE) {
            return new StatEffects(0, 5, 15, 0);
        }
        if (score >= PASS_SCORE) {
            return new StatEffects(0, 0, 5, 0);
        }
        return new StatEffects(0, -10, -10, 0);
    }
}
