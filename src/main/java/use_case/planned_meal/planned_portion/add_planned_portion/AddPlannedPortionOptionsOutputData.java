package use_case.planned_meal.planned_portion.add_planned_portion;

import java.time.LocalDate;
import java.util.List;

/** Scheduled slot and Food Bank choices for adding a Planned portion. */
public class AddPlannedPortionOptionsOutputData {

    private final LocalDate date;
    private final List<AddPlannedPortionOption> mealSlots;
    private final List<AddPlannedPortionOption> foods;

    public AddPlannedPortionOptionsOutputData(
            LocalDate date,
            List<AddPlannedPortionOption> mealSlots,
            List<AddPlannedPortionOption> foods) {
        this.date = date;
        this.mealSlots = List.copyOf(mealSlots);
        this.foods = List.copyOf(foods);
    }

    public LocalDate getDate() {
        return date;
    }

    public List<AddPlannedPortionOption> getMealSlots() {
        return mealSlots;
    }

    public List<AddPlannedPortionOption> getFoods() {
        return foods;
    }
}
