package interface_adapter.view_pet_details;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import interface_adapter.ViewManagerModel;
import test_support.CatProfiles;
import use_case.view_pet_details.PetProfile;
import use_case.view_pet_details.ViewPetDetailsInputData;
import use_case.view_pet_details.ViewPetDetailsInteractor;
import use_case.view_pet_details.ViewPetDetailsOutputData;

class ViewPetDetailsPresenterTest {
    private final PetDetailViewModel viewModel = new PetDetailViewModel();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final ViewPetDetailsPresenter presenter = new ViewPetDetailsPresenter(viewModel, viewManagerModel);

    private PetProfile pet(String notes, List<String> tags) {
        return new PetProfile("7", "Miso", "CAT", "Tabby", 2, "FEMALE", tags, notes, true, true, false,
                new BigDecimal("150"), "", "AVAILABLE", "", "", null);
    }

    @Test
    void writesTheProfileAsText() {
        presenter.presentPet(new ViewPetDetailsOutputData(
                pet("Eats special food", List.of("CALM", "GOOD_WITH_KIDS"))));

        final PetDetailState state = viewModel.getState();
        assertEquals("7", state.getPetId());
        assertEquals("Miso", state.getName());
        assertEquals("Cat, Tabby, 2 years old", state.getSummary());
        assertTrue(state.getDetailLines().contains("Temperament: Calm, Good with kids"));
        assertTrue(state.getHealthLines().contains("Health notes: Eats special food"));
        assertTrue(state.getHealthLines().contains("Needs daily medication: Yes"));
        assertTrue(state.getHealthLines().contains("Vaccinated: Yes"));
        assertTrue(state.getHealthLines().contains("Spayed or neutered: No"));
        assertTrue(state.getDetailLines().contains("Adoption fee: $150.00"));
        assertTrue(state.getDetailLines().contains("Status: Available"));
    }

    @Test
    void emptyFieldsAreWrittenOutInWords() {
        presenter.presentPet(new ViewPetDetailsOutputData(pet("", List.of())));

        assertTrue(viewModel.getState().getDetailLines().contains("Temperament: None listed"));
        assertTrue(viewModel.getState().getHealthLines().contains("Health notes: None"));
    }

    @Test
    void basicInfoListsBreedStageSexColorAndHair() {
        final PetProfile profile = new PetProfile("8", "Kiki", "CAT", "Siamese", 9, "MALE", List.of(), "", false,
                false, true, null, "", "AVAILABLE", "Cream", "Long", Boolean.FALSE);

        presenter.presentPet(new ViewPetDetailsOutputData(profile));

        final PetDetailState state = viewModel.getState();
        assertEquals(List.of("Breed: Siamese", "Age: Senior", "Sex: Male", "Color: Cream", "Hair length: Long"),
                state.getBasicInfo());
        assertTrue(state.getDetailLines().contains("Microchipped: No"));
        assertTrue(state.getDetailLines().contains("Adoption fee: Not listed"));
        assertTrue(state.getHealthLines().contains("Vaccinated: No"));
        assertTrue(state.getHealthLines().contains("Spayed or neutered: Yes"));
    }

    @Test
    void localProfileDisplaysAdditionalDetails() {
        new ViewPetDetailsInteractor(id -> Optional.of(CatProfiles.createPets().get(0)), presenter)
                .execute(new ViewPetDetailsInputData("any"));

        final PetDetailState state = viewModel.getState();
        assertEquals("Cocoa", state.getName());
        assertEquals(List.of("Breed: Snowshoe", "Age: Senior", "Sex: Female", "Color: Chocolate",
                "Hair length: Short"), state.getBasicInfo());
        assertTrue(state.getDetailLines().contains("Microchipped: Yes"));
        assertTrue(state.getDetailLines().contains("Adoption fee: Not listed"));
        assertTrue(state.getHealthLines().contains("Vaccinated: Yes"));
        assertTrue(state.getHealthLines().contains("Spayed or neutered: Yes"));
    }

    @Test
    void unlistedColorHairAndMicrochipAreWrittenOutInWords() {
        presenter.presentPet(new ViewPetDetailsOutputData(pet("", List.of())));

        final PetDetailState state = viewModel.getState();
        assertTrue(state.getBasicInfo().contains("Color: Not listed"));
        assertTrue(state.getBasicInfo().contains("Hair length: Not listed"));
        assertTrue(state.getDetailLines().contains("Microchipped: Not listed"));
    }

    @Test
    void displaysTheRescueDescriptionAndKeepsUnknownHealthFieldsUnlisted() {
        final PetProfile.Source source = new PetProfile.Source("Sample Rescue", "https://rescue.example.test",
                "Enjoys sitting by the window.", "6 months old", "KITTEN", true, null);
        final PetProfile profile = new PetProfile("7", "Cocoa", "CAT", "Tabby", 0, "FEMALE", List.of(),
                "", false, true, false, null, "", "AVAILABLE", "", "", null, source);
        presenter.presentPet(new ViewPetDetailsOutputData(profile));

        final PetDetailState state = viewModel.getState();
        assertEquals("Enjoys sitting by the window.", state.getDescription());
        assertEquals("Sample Rescue", state.getOrganization());
        assertEquals("https://rescue.example.test", state.getWebsite());
        assertTrue(state.getBasicInfo().contains("Age: Kitten"));
        assertEquals("Cat, Tabby, 6 months old", state.getSummary());
        assertTrue(state.getHealthLines().contains("Spayed or neutered: Not listed"));
    }

    @Test
    void switchesToTheDetailPageAndNotifiesTheView() {
        final List<String> events = new ArrayList<>();
        viewModel.addListener(() -> events.add("state"));
        viewManagerModel.addListener(() -> events.add("view:" + viewManagerModel.getActiveView()));

        presenter.presentPet(new ViewPetDetailsOutputData(pet("", List.of())));

        assertEquals(List.of("state", "view:" + PetDetailViewModel.VIEW_NAME), events);
    }

    @Test
    void notFoundShowsTheMessage() {
        presenter.presentNotFound("This cat is no longer available.");

        assertEquals("This cat is no longer available.", viewModel.getState().getErrorMessage());
        assertEquals(PetDetailViewModel.VIEW_NAME, viewManagerModel.getActiveView());
    }
}
