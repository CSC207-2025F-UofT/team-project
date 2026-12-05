package trivia.use_case.generate_quiz;

/** Commands for the generate-quiz use case. */
public interface GenerateQuizInputBoundary {
    void loadCategories();

    void generate(GenerateQuizInputData input);

    void confirm();

    void discard();
}
