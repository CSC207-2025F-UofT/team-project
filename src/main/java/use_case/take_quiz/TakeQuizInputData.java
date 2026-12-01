package use_case.take_quiz;

import java.util.List;

/**
 * The answers the quiz taker has given so far, in question order.
 * Each number is the index of the chosen option (0 = first option).
 * An empty list means the quiz is just starting.
 */

public class TakeQuizInputData {
    private final List<Integer> chosenIndices;

    public TakeQuizInputData(List<Integer> chosenIndices) {
        this.chosenIndices = List.copyOf(chosenIndices);
    }

    public List<Integer> getChosenIndices() {
        return chosenIndices;
    }
}

