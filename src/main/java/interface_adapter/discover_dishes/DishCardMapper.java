package interface_adapter.discover_dishes;

import use_case.DishData;

public final class DishCardMapper {
    private DishCardMapper() {
    }

    public static DishCardData toCard(DishData dish) {
        return new DishCardData(dish.id, dish.name, dish.countryCode, dish.category,
                dish.imageUrl, dish.instruction, dish.manual);
    }

    public static DishData toInput(DishCardData card) {
        return new DishData(card.id, card.name, card.countryCode, card.category,
                card.imageUrl, card.instruction, card.manual);
    }
}
