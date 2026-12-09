package use_case.planned_meal.planned_portion.add_planned_portion;

/** An ID and display name for either a meal slot or a Food Bank item. */
public class AddPlannedPortionOption {

    private final String id;
    private final String name;

    public AddPlannedPortionOption(String id, String name) {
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
