package use_case.import_food;

import entity.FoodItem;

public final class FoodSearchMatch {
    private final String name;
    private final FoodItem localFood;
    private final Integer externalId;

    private FoodSearchMatch(String name, FoodItem localFood, Integer externalId) {
        this.name = name;
        this.localFood = localFood;
        this.externalId = externalId;
    }

    public static FoodSearchMatch local(FoodItem food) {
        return new FoodSearchMatch(food.getName(), food, null);
    }

    public static FoodSearchMatch external(int id, String name) {
        return new FoodSearchMatch(name, null, id);
    }

    public String getName() {
        return name;
    }

    public FoodItem getLocalFood() {
        return localFood;
    }

    public Integer getExternalId() {
        return externalId;
    }
}
