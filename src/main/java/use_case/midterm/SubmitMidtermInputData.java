package use_case.midterm;

import java.util.List;

/**
 * What the player hands in at the end of a midterm.
 *
 * The words that were on the paper come back together with the answers.
 * The use case keeps nothing between "start" and "submit", the same way
 * a conversation hands its node id back with every response.
 */
public class SubmitMidtermInputData {

    private final List<String> words;
    private final List<String> answers;

    /**
     * @param words   the words that were on the paper
     * @param answers the words the player typed, one word per entry
     */
    public SubmitMidtermInputData(List<String> words, List<String> answers) {
        this.words = words;
        this.answers = answers;
    }

    public List<String> getWords() {
        return words;
    }

    public List<String> getAnswers() {
        return answers;
    }
}
