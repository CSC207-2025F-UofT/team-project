package interface_adapter.browse_pets;

import java.util.List;

import use_case.browse_pets.PetFilter;
import use_case.browse_pets.VaccinatedFilter;

/** The gallery's vaccination choices. */
public final class HealthFilterSpec implements FilterSpec {
    private static final List<FilterOption> OPTIONS = List.of(
            new FilterOption("ANY", "Any"), new FilterOption("YES", "Yes"),
            new FilterOption("NO", "No"), new FilterOption("NOT_LISTED", "Not listed"));

    @Override
    public String getId() {
        return "vaccinated";
    }

    @Override
    public String getLabel() {
        return "Vaccinated";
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
            case "YES" -> List.of(new VaccinatedFilter());
            case "NO" -> List.of(new VaccinatedFilter(false));
            case "NOT_LISTED" -> List.of(new VaccinatedFilter(null));
            default -> List.of();
        };
    }

}
