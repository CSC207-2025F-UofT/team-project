package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a group of {@link ClothingItem}s worn together: a required {@code top},
 * an optional {@code bottom} ({@code null} for a dress), and optional top {@code layers}.
 */
public class Outfit {


    private final ClothingItem top;
    private final ClothingItem bottom;
    private final List<ClothingItem> layers;

    /**
     * Constructs an {@code Outfit} with a top, optional bottom item, and optional top layers.
     *
     * @param top    the {@link ClothingItem} chosen for the top
     * @param bottom the {@link ClothingItem} chosen for the bottom
     * @param layers optional layering {@link ClothingItem}s worn with the top
     */


    public Outfit(ClothingItem top, ClothingItem bottom, List<ClothingItem> layers) {
        this.top = Objects.requireNonNull(top, "Top cannot be null");
        this.bottom = bottom;
        if (layers == null || layers.isEmpty()) {
            this.layers = Collections.emptyList();
        } else {
            List<ClothingItem> copy = new ArrayList<>();
            for (ClothingItem layerItem : layers) {
                copy.add(Objects.requireNonNull(layerItem, "Layer item cannot be null"));
            }
            this.layers = Collections.unmodifiableList(copy);
        }
    }

    /**
     * Constructs an {@code Outfit} with a top and bottom item (no extra layers).
     * For a dress, pass the dress as {@code top} and {@code null} for {@code bottom}.
     *
     * @param top    the top {@link ClothingItem}
     * @param bottom the bottom {@link ClothingItem}, or {@code null} for a dress
     */
    public Outfit(ClothingItem top, ClothingItem bottom) {
        this(top, bottom, Collections.emptyList());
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
     * Returns the bottom item in this outfit, or {@code null} for a dress.
     *
     * @return the bottom {@link ClothingItem}, or {@code null}
     */
    public ClothingItem getBottom() {
        return bottom;
    }

    /**
     * Returns an unmodifiable list of top layer items in this outfit.
     *
     * @return list of layer {@link ClothingItem}s
     */
    public List<ClothingItem> getLayers() {
        return layers;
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
        for (ClothingItem item : getAllItems()) {
            if (item.getCategory() == category) {
                return true;
            }
        }
        return false;
    }

    private List<ClothingItem> getAllItems() {
        List<ClothingItem> all = new ArrayList<>();
        all.add(top);
        if (bottom != null) {
            all.add(bottom);
        }
        all.addAll(layers);
        return all;
    }

    /**
     * Checks whether every item in this outfit can be worn at the given warmth level.
     *
     * @param warmthLevel warmth value on the -10 to 10 scale
     * @return {@code true} if all items in the outfit include {@code warmthLevel}
     */
    public boolean supportsWarmthLevel(int warmthLevel) {
        for (ClothingItem item : getAllItems()) {
            List<Integer> levels = item.getWarmthLevels();
            if (levels == null || !levels.contains(warmthLevel)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks whether every item in this outfit supports at least one of the target warmth levels
     * (such as the list returned by {@link WeatherData#getWarmthLevels()}).
     *
     * @param targetWarmthLevels list of warmth levels from weather data
     * @return {@code true} if all items share at least one target warmth level
     */
    public boolean supportsAnyWarmthLevel(List<Integer> targetWarmthLevels) {
        if (targetWarmthLevels == null || targetWarmthLevels.isEmpty()) {
            return true;
        }
        for (Integer level : targetWarmthLevels) {
            if (level != null && supportsWarmthLevel(level)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the highest warmth level across all items in this outfit,
     * or {@link Integer#MIN_VALUE} if no warmth levels are present.
     *
     * @return maximum warmth level supported by any item in the outfit
     */
    public int getMaxWarmthLevel() {
        int max = Integer.MIN_VALUE;
        for (ClothingItem item : getAllItems()) {
            List<Integer> levels = item.getWarmthLevels();
            if (levels != null) {
                for (Integer level : levels) {
                    if (level != null && level > max) {
                        max = level;
                    }
                }
            }
        }
        return max;
    }

    /**
     * Returns the lowest warmth level across all items in this outfit,
     * or {@link Integer#MAX_VALUE} if no warmth levels are present.
     *
     * @return minimum warmth level supported by any item in the outfit
     */
    public int getMinWarmthLevel() {
        int min = Integer.MAX_VALUE;
        for (ClothingItem item : getAllItems()) {
            List<Integer> levels = item.getWarmthLevels();
            if (levels != null) {
                for (Integer level : levels) {
                    if (level != null && level < min) {
                        min = level;
                    }
                }
            }
        }
        return min;
    }

}
