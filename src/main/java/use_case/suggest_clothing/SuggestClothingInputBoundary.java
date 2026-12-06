package use_case.suggest_clothing;

import java.util.List;

/** UC4: rank one wardrobe column by how well it goes with the items picked so far. */
public interface SuggestClothingInputBoundary {
    /**
     * Sort every item of {@code targetType} from most to least compatible.
     * Selected items of the target type itself are ignored when scoring (the user is
     * looking for a replacement), but they still appear in the ranked list.
     *
     * @param selectedIds ids of the items currently in the outfit
     * @param targetType  the column to rank, a ClothingType name such as "BOTTOM"
     */
    void suggest(List<String> selectedIds, String targetType);
}
