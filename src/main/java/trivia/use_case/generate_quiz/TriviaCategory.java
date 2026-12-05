package trivia.use_case.generate_quiz;

/** A category offered by the trivia source. */
public final class TriviaCategory {
    private final int id;
    private final String name;

    public TriviaCategory(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
