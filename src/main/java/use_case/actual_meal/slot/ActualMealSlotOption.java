package use_case.actual_meal.slot;

/** A selectable Actual meal slot, independent of the planned slot catalog. */
public final class ActualMealSlotOption {
    private final String id;
    private final String name;

    public ActualMealSlotOption(String id, String name) {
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
