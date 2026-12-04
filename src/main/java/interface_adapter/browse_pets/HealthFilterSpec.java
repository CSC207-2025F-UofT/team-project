package interface_adapter.browse_pets;

import java.util.List;

import use_case.browse_pets.ListingHealthFilter;
import use_case.browse_pets.ListingHealthFilter.Field;
import use_case.browse_pets.PetFilter;

/** The shared choices for the health facts shown on a cat's profile. */
public abstract class HealthFilterSpec implements FilterSpec {
    private static final List<FilterOption> OPTIONS = List.of(
            new FilterOption("ANY", "Any"), new FilterOption("YES", "Yes"),
            new FilterOption("NO", "No"), new FilterOption("NOT_LISTED", "Not listed"));

    private final String id;
    private final String label;
    private final Field field;

    private HealthFilterSpec(String id, String label, Field field) {
        this.id = id;
        this.label = label;
        this.field = field;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getLabel() {
        return label;
    }

    @Override
    public Control getControl() {
        return Control.SINGLE_CHOICE;
    }

    @Override
    public List<FilterOption> getOptions() {
        return OPTIONS;
    }

    @Override
    public List<PetFilter> toFilters(List<String> chosen) {
        if (chosen.isEmpty()) {
            return List.of();
        }
        return switch (chosen.get(0)) {
            case "YES" -> List.of(new ListingHealthFilter(field, true));
            case "NO" -> List.of(new ListingHealthFilter(field, false));
            case "NOT_LISTED" -> List.of(new ListingHealthFilter(field, null));
            default -> List.of();
        };
    }

    /** Filters by reported microchip status. */
    public static final class Microchipped extends HealthFilterSpec {
        /** Creates the microchip status filter control. */
        public Microchipped() {
            super("microchipped", "Microchipped", Field.MICROCHIPPED);
        }
    }

    /** Filters by reported vaccination status. */
    public static final class Vaccinated extends HealthFilterSpec {
        /** Creates the vaccination status filter control. */
        public Vaccinated() {
            super("vaccinated", "Vaccinated", Field.VACCINATED);
        }
    }

    /** Filters by reported spay or neuter status. */
    public static final class SpayedNeutered extends HealthFilterSpec {
        /** Creates the spay or neuter status filter control. */
        public SpayedNeutered() {
            super("spayedNeutered", "Spayed or neutered", Field.SPAYED_NEUTERED);
        }
    }
}
