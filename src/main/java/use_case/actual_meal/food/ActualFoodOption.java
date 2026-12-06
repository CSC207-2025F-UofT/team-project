package use_case.actual_meal.food;

/** A Food Bank item available for an Actual meal. */
public final class ActualFoodOption {
    private final String id;
    private final String name;

    public ActualFoodOption(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
