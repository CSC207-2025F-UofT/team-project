package entity.specification;

import entity.Outfit;
import java.util.Locale;

/** Matches outfit names independently of the computer's locale. */
public final class OutfitNameContains implements Specification<Outfit> {
    private final String query;

    public OutfitNameContains(String query) {
        this.query = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean isSatisfiedBy(Outfit outfit) {
        return outfit.getName().toLowerCase(Locale.ROOT).contains(query);
    }
}
