package trivia.use_case.generate_quiz;

/** What the creator chose on the generate form. */
public final class GenerateQuizInputData {
    private final String title;
    private final Integer categoryId;
    private final String difficulty;
    private final int amount;

    public GenerateQuizInputData(String title, Integer categoryId, String difficulty, int amount) {
        this.title = title;
        this.categoryId = categoryId;
        this.difficulty = difficulty;
        this.amount = amount;
    }

    public String getTitle() {
        return title;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public int getAmount() {
        return amount;
    }
}
