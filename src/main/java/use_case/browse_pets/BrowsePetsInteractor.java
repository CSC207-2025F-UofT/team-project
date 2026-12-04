package use_case.browse_pets;

import java.util.List;
import java.util.stream.Collectors;

import entity.ExternalPetListing;
import entity.Pet;

/**
 * Lists available pets that pass every requested filter.
 */
public class BrowsePetsInteractor implements BrowsePetsInputBoundary {
    private final BrowsePetsDataAccessInterface dataAccess;
    private final BrowsePetsOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param dataAccess where pets are read from
     * @param presenter where the result goes
     */
    public BrowsePetsInteractor(BrowsePetsDataAccessInterface dataAccess, BrowsePetsOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(BrowsePetsInputData inputData) {
        final List<PetFilter> filters = inputData.getFilters();
        final List<Pet> available = dataAccess.getAvailablePets();
        final List<PetSummary> matches = available.stream()
                .filter(pet -> filters.stream().allMatch(filter -> filter.matches(pet)))
                .map(BrowsePetsInteractor::summarize)
                .collect(Collectors.toList());
        presenter.presentPets(new BrowsePetsOutputData(matches, available.size()));
    }

    private static PetSummary summarize(Pet pet) {
        final ExternalPetListing source = pet.getExternalListing();
        return new PetSummary(pet.getId(), pet.getName(), pet.getSpecies().name(), pet.getBreed(),
                pet.getAgeYears(), pet.getStatus().name(), pet.getPhotoPath(), pet.getSex().name(),
                source == null ? "" : source.ageLabel(), source == null ? "" : source.organization(),
                source == null ? "" : source.website());
    }
}
