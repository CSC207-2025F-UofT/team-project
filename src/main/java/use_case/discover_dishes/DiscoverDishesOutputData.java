package use_case.discover_dishes;

import use_case.DishData;

/** Pairs one recipe with its position on the requested results page. */
public final class DiscoverDishesOutputData {
    private final DishData dish;
    private final int indexOfDish;

    /**
     * Assigns a recipe to a result slot on the requested page.
     *
     * @param dish recipe associated with this operation
     * @param indexOfDish zero-based position on the results page
     */
    public DiscoverDishesOutputData(DishData dish, int indexOfDish) {
        this.dish = dish;
        this.indexOfDish = indexOfDish;
    }

    /**
     * Supplies the recipe associated with this result slot.
     *
     * @return the associated recipe
     */
    public DishData getDish() {
        return dish;
    }

    /**
     * Identifies where to place the search result.
     *
     * @return the zero-based slot on the requested page
     */
    public int getIndexOfDish() {
        return indexOfDish;
    }
}
