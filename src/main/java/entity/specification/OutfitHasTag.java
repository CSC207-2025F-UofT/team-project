package entity.specification;

import entity.Outfit;
import java.util.Objects;

/** Matches outfits associated with a specific tag ID. */
public final class OutfitHasTag implements Specification<Outfit> {
    private final String tagId;

    public OutfitHasTag(String tagId) {
        this.tagId = Objects.requireNonNull(tagId);
    }

    @Override
    public boolean isSatisfiedBy(Outfit outfit) {
        return outfit.getTagIds().contains(tagId);
    }
}
