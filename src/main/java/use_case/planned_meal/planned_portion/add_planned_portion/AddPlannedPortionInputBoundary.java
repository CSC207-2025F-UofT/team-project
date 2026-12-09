package use_case.planned_meal.planned_portion.add_planned_portion;
import java.time.LocalDate;

/** Adds food portions to meals in an existing daily plan. */
public interface AddPlannedPortionInputBoundary {

    /**
     * Adds a Food Bank item to a scheduled meal slot.
     *
     * @param inputData date, slot, food ID, and quantity in grams
     */
    void execute(AddPlannedPortionInputData inputData);

    /**
     * Loads scheduled slots and Food Bank items available for selection.
     *
     * @param date date of the existing plan
     */
    void loadOptions(LocalDate date);

    /**
     * Lists the portions already in one scheduled slot.
     *
     * @param date date of the existing plan
     * @param mealSlotId slot whose portions are requested
     */
    void loadPortions(LocalDate date, String mealSlotId);
}

