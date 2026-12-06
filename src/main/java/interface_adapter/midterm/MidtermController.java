package interface_adapter.midterm;

import use_case.midterm.MidtermInputBoundary;
import use_case.midterm.SubmitMidtermInputData;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns button presses on the game, location and midterm screens into
 * calls on the midterm use case.
 */
public class MidtermController {

    private final MidtermInputBoundary midtermInteractor;

    public MidtermController(MidtermInputBoundary midtermInteractor) {
        this.midtermInteractor = midtermInteractor;
    }

    /** The player may have moved, so check whether there is a midterm here. */
    public void lookAround() {
        midtermInteractor.lookAround();
    }

    /** The player pressed "Sit the midterm". */
    public void start() {
        midtermInteractor.start();
    }

    /**
     * The player pressed "Hand in".
     *
     * @param words     the words that were on the paper
     * @param typedText everything the player typed in the answer box
     */
    public void submit(List<String> words, String typedText) {
        midtermInteractor.submit(new SubmitMidtermInputData(words, splitIntoWords(typedText)));
    }

    /** The player pressed the button to leave after reading the result. */
    public void leave() {
        midtermInteractor.leave();
    }

    /**
     * Cuts the answer box's text into single words. The player can put
     * spaces, new lines, commas or semicolons between their answers.
     */
    static List<String> splitIntoWords(String typedText) {
        List<String> answers = new ArrayList<String>();
        if (typedText == null) {
            return answers;
        }
        String[] pieces = typedText.split("[\\s,;]+");
        for (int i = 0; i < pieces.length; i++) {
            // Text that starts with a space gives an empty first piece.
            if (!pieces[i].isEmpty()) {
                answers.add(pieces[i]);
            }
        }
        return answers;
    }
}
