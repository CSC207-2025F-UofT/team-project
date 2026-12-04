package interface_adapter.view_pet_details;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

import interface_adapter.ViewManagerModel;
import entity.PetAgeGroup;
import interface_adapter.browse_pets.FilterLabels;
import use_case.view_pet_details.PetProfile;
import use_case.view_pet_details.ViewPetDetailsOutputBoundary;
import use_case.view_pet_details.ViewPetDetailsOutputData;

/**
 * Writes a cat's profile as text for the detail page, then asks the view manager to show that page.
 */
public class ViewPetDetailsPresenter implements ViewPetDetailsOutputBoundary {
    private static final String NOT_LISTED = "Not listed";

    private final PetDetailViewModel viewModel;
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates the presenter.
     *
     * @param viewModel the model the detail page listens to
     * @param viewManagerModel the model that chooses which screen shows
     */
    public ViewPetDetailsPresenter(PetDetailViewModel viewModel, ViewManagerModel viewManagerModel) {
        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void presentPet(ViewPetDetailsOutputData outputData) {
        final PetProfile pet = outputData.getPet();
        final PetDetailState state = new PetDetailState();
        state.setPetId(pet.getPetId());
        state.setName(pet.getName());
        state.setSummary(describe(pet));
        state.setPhotoPath(pet.getPhotoPath());
        state.setBasicInfo(basicInfoOf(pet));
        state.setDetailLines(detailsOf(pet));
        state.setHealthLines(healthOf(pet));
        final PetProfile.Source source = pet.getSource();
        if (source != null) {
            state.setOrganization(source.organization());
            state.setWebsite(source.website());
            state.setDescription(source.description());
        }
        publish(state);
    }

    @Override
    public void presentNotFound(String message) {
        final PetDetailState state = new PetDetailState();
        state.setErrorMessage(message);
        publish(state);
    }

    private void publish(PetDetailState state) {
        viewModel.setState(state);
        viewModel.notifyStateChanged();
        viewManagerModel.setActiveView(PetDetailViewModel.VIEW_NAME);
    }

    private static String describe(PetProfile pet) {
        final PetProfile.Source source = pet.getSource();
        final String age = source == null ? ageText(pet.getAgeYears()) : source.ageLabel();
        return capitalize(pet.getSpecies()) + ", " + pet.getBreed() + ", " + age;
    }

    private static String ageText(int years) {
        return years == 1 ? "1 year old" : years + " years old";
    }

    private static List<String> basicInfoOf(PetProfile pet) {
        final PetProfile.Source source = pet.getSource();
        final String group = source == null ? PetAgeGroup.fromYears(pet.getAgeYears()).name() : source.ageGroup();
        final String age = PetAgeGroup.UNKNOWN.name().equals(group) ? NOT_LISTED : capitalize(group);
        return List.of(
                "Breed: " + pet.getBreed(),
                "Age: " + age,
                "Sex: " + capitalize(pet.getSex()),
                "Color: " + orNotListed(pet.getColor()),
                "Hair length: " + orNotListed(pet.getHairLength()));
    }

    private static List<String> detailsOf(PetProfile pet) {
        final Boolean microchipped = pet.getMicrochipped();
        final BigDecimal fee = pet.getAdoptionFee();
        final String microchipText = microchipped == null ? NOT_LISTED : yesNo(microchipped);
        final String feeText = fee == null ? NOT_LISTED : "$" + fee.setScale(2, RoundingMode.HALF_UP);
        return List.of(
                "Microchipped: " + microchipText,
                "Temperament: " + temperamentText(pet),
                "Adoption fee: " + feeText,
                "Status: " + capitalize(pet.getStatus()));
    }

    private static List<String> healthOf(PetProfile pet) {
        final PetProfile.Source source = pet.getSource();
        if (source != null) {
            return List.of("Vaccinated: " + reportedHealth(source.vaccinated()),
                    "Spayed or neutered: " + reportedHealth(source.spayedNeutered()),
                    "Health notes: " + orNotListed(pet.getHealthNotes()));
        }
        final String notes = pet.getHealthNotes().isEmpty() ? "None" : pet.getHealthNotes();
        return List.of(
                "Vaccinated: " + yesNo(pet.isVaccinated()),
                "Spayed or neutered: " + yesNo(pet.isSpayedNeutered()),
                "Needs daily medication: " + yesNo(pet.needsMedication()),
                "Health notes: " + notes);
    }

    private static String reportedHealth(Boolean value) {
        return value == null ? NOT_LISTED : yesNo(value);
    }

    private static String temperamentText(PetProfile pet) {
        if (pet.getTemperaments().isEmpty()) {
            return "None listed";
        }
        return pet.getTemperaments().stream().map(FilterLabels::temperament).collect(Collectors.joining(", "));
    }

    private static String orNotListed(String value) {
        return value.isEmpty() ? NOT_LISTED : value;
    }

    private static String yesNo(boolean value) {
        return value ? "Yes" : "No";
    }

    private static String capitalize(String text) {
        return text.substring(0, 1) + text.substring(1).toLowerCase();
    }
}
