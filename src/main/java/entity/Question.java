package entity;

import java.util.List;

/**
 * A quiz question and its answer options.
 */
public class Question {
    public static final int MIN_OPTIONS = 2;
    /** The most options a question can have, so every question fits on the quiz screen.*/
    public static final int MAX_OPTIONS = 8;
    private final String text;
    private final List<AnswerOption> options;

    /**
     * @throws IllegalArgumentException if there are fewer than MIN_OPTIONS or more than MAX_OPTIONS options
     */
    public Question(String text, List<AnswerOption> options) {
        if (options.size() <  MIN_OPTIONS || options.size() > MAX_OPTIONS) {
            throw new IllegalArgumentException("A question needs " + MIN_OPTIONS + " to " + MAX_OPTIONS + " options.");
        }
        this.text = text;
        this.options = List.copyOf(options);
    }

    public String getText() {
        return text;
    }

    public List<AnswerOption> getOptions() {
        return options;
    }

    public AnswerOption getOption(int index) {
        return options.get(index);
    }
}
