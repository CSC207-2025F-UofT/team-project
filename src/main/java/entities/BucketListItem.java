package entities;

import java.time.LocalDate;

/** A dish saved to a passport, with its save date and completion status. */
public class BucketListItem {
    private final String id;
    private final Dish dish;
    private final LocalDate addedOn;
    private boolean completed = false;

    /**
     * Records a newly saved dish with its own entry ID and save date.
     *
     * @param id identifier of the saved entry in the passport
     * @param dish recipe associated with this operation
     * @param addedOn date the user saved the dish
     */
    public BucketListItem(String id, Dish dish, LocalDate addedOn) {
        this.id = id;
        this.dish = dish;
        this.addedOn = addedOn;
    }

    /**
     * Identifies this saved entry.
     *
     * @return the saved entry identifier
     */
    public String getId() {
        return this.id;
    }

    /**
     * Supplies the recipe associated with this saved entry.
     *
     * @return the associated recipe
     */
    public Dish getDish() {
        return this.dish;
    }

    /**
     * Identifies when the user saved the dish.
     *
     * @return the original save date
     */
    public LocalDate getAddedOn() {
        return this.addedOn;
    }

    /** Marks this saved dish as eaten. */
    public void markCompleted() {
        this.completed = true;
    }

    public boolean isCompleted() {
        return this.completed;
    }
}
