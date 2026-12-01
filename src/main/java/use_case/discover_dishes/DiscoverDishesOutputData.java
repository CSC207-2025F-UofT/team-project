package use_case.discover_dishes;

import use_case.DishData;

public final class DiscoverDishesOutputData {
    private final DishData dish;
    private final int indexOfDish;

    public DiscoverDishesOutputData(DishData dish, int indexOfDish) {
        this.dish = dish;
        this.indexOfDish = indexOfDish;
    }

    public DishData getDish() {
        return dish;
    }

    public int getIndexOfDish() {
        return indexOfDish;
    }
}
