package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A group of ClothingItems worn together (top, bottom).
 * Knows its own total warmth and whether it contains a given category.
 * TODO: for sofiia
 */
public class Outfit {


    private final ClothingItem top;
    private final ClothingItem bottom;

    /**
     * Constructs an {@code Outfit} with a required top and bottom.
     *
     * @param top    the {@link ClothingItem} chosen for the top
     * @param bottom the {@link ClothingItem} chosen for the bottom
     */

    //figure out how to work the layers for the top
    public Outfit(ClothingItem top, ClothingItem bottom) {
        this.top = Objects.requireNonNull(top, "Top cannot be null");
        this.bottom = bottom;
    }

    /**
     * Returns the top item in this outfit.
     *
     * @return the top {@link ClothingItem}
     */
    public ClothingItem getTop() {
        return top;
    }

    /**
     * Returns the bottom item in this outfit.
     *
     * @return the bottom {@link ClothingItem}
     */
    public ClothingItem getBottom() {
        return bottom;
    }
    /**
     * Returns the combined warmth rating of the items in this outfit.
     *
     * @return sum of {@link ClothingItem#getWarmthLevels()} for present items
     */

    // redo the method to adjust the format of the warmth levels
    public int getTotalWarmth() {
        int totalwarmth = top.get();
        if (bottom != null) {
            totalwarmth += bottom.getWeatherRating();
        }
        return totalwarmth;
    }

    /**
     * Checks whether this outfit includes an item in the given {@link Category}.
     *
     * @param category the {@link Category} to check for
     * @return {@code true} if an item in the outfit matches {@code category}
     */
    public boolean containsCategory(Category category) {
        if (category == null) {
            return false;
        }
        if (top.getCategory() == category) {
            return true;
        }
        return bottom != null && bottom.getCategory() == category;
    }

}
