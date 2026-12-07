package entity;

import java.util.List;

/**
 * Factory for creating Answer objects
 */
public class AnswerFactory {

    /**
     * @param primaryAnswer The primary answer, representative of this entity
     * @param acceptedVariants A list of acceptable answers that are variants on the primary answer
     * @param score The number of points associated with this Answer
     * @return An Answer made up of the components that were passed in
     */
    public Answer create(String primaryAnswer, List<String> acceptedVariants, int score) {
        return new Answer(primaryAnswer, acceptedVariants, score);
    }
}
