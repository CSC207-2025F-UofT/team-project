package entity.state;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

/** The original question, ordered choices and expected answer retained for restoration. */
public final class TriviaState {
    private final String prompt;
    private final List<String> choices;
    private final String expectedAnswer;

    public TriviaState(String prompt, List<String> choices, String expectedAnswer) {
        if (prompt == null || prompt.isBlank() || expectedAnswer == null || expectedAnswer.isBlank()) {
            throw new IllegalArgumentException("A prompt and expected answer are required");
        }
        this.choices = List.copyOf(choices);
        if (this.choices.stream().anyMatch(String::isBlank)
                || new HashSet<>(this.choices).size() != this.choices.size()) {
            throw new IllegalArgumentException("Choices must be nonblank and distinct");
        }
        this.prompt = prompt;
        this.expectedAnswer = expectedAnswer;
    }

    public String prompt() {
        return prompt;
    }

    public List<String> choices() {
        return choices;
    }

    public String expectedAnswer() {
        return expectedAnswer;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof TriviaState)) {
            return false;
        }
        TriviaState that = (TriviaState) other;
        return prompt.equals(that.prompt) && choices.equals(that.choices)
                && expectedAnswer.equals(that.expectedAnswer);
    }

    @Override
    public int hashCode() {
        return Objects.hash(prompt, choices, expectedAnswer);
    }
}
