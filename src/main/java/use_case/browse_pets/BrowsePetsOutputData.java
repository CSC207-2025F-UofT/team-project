package use_case.browse_pets;

import java.util.List;

/**
 * The cats that passed the filters, as plain summaries.
 */
public class BrowsePetsOutputData {
    private final List<PetSummary> pets;
    private final int availableCount;

    /**
     * Creates the output.
     *
     * @param pets the matching cats
     * @param availableCount how many cats can be adopted right now, before any filter
     */
    public BrowsePetsOutputData(List<PetSummary> pets, int availableCount) {
        this.pets = List.copyOf(pets);
        this.availableCount = availableCount;
    }

    /**
     * Returns the matching cats.
     *
     * @return the summaries, empty if none matched
     */
    public List<PetSummary> getPets() {
        return pets;
    }

    /**
     * Returns how many cats can be adopted right now, whatever the filters say. Zero means the shelter has no
     * cat to show, which is different from no cat matching the filters.
     *
     * @return the number of available cats
     */
    public int getAvailableCount() {
        return availableCount;
    }
}
