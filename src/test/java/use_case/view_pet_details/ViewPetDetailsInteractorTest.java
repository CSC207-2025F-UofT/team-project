package use_case.view_pet_details;

import entity.Pet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ViewPetDetailsInteractorTest {

  private final Pet mockPet = new Pet(
          "TEST-PET-001",
          "Mochi",
          "Golden Retriever",
          "Female",
          true,
          2,
          25.5,
          ""
  );

  private static class FakePresenter
          implements ViewPetDetailsOutputBoundary {

    ViewPetDetailsOutputData outputData;
    String errorMessage;

    @Override
    public void prepareSuccessView(
            ViewPetDetailsOutputData outputData) {

      this.outputData = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      this.errorMessage = errorMessage;
    }
  }

  @Test
  void successfullyRetrievesPetDetails() {

    ViewPetDetailsDataAccessInterface dao =
            petId -> mockPet;

    FakePresenter presenter = new FakePresenter();

    ViewPetDetailsInteractor interactor =
            new ViewPetDetailsInteractor(dao, presenter);

    interactor.execute(
            new ViewPetDetailsInputData("TEST-PET-001"));

    assertNotNull(presenter.outputData);
    assertNull(presenter.errorMessage);

    assertEquals("TEST-PET-001",
            presenter.outputData.getPetId());

    assertEquals("Mochi",
            presenter.outputData.getName());

    assertEquals("Golden Retriever",
            presenter.outputData.getBreed());

    assertEquals("Female",
            presenter.outputData.getGender());

    assertEquals(2,
            presenter.outputData.getAge());

    assertEquals(25.5,
            presenter.outputData.getWeight(), 0.001);

    assertTrue(
            presenter.outputData.isVaccinated());
  }

  @Test
  void failsWhenPetDoesNotExist() {

    ViewPetDetailsDataAccessInterface dao =
            petId -> null;

    FakePresenter presenter = new FakePresenter();

    ViewPetDetailsInteractor interactor =
            new ViewPetDetailsInteractor(dao, presenter);

    interactor.execute(
            new ViewPetDetailsInputData("NONEXISTENT"));

    assertNull(presenter.outputData);

    assertEquals(
            "This pet could not be found.",
            presenter.errorMessage);
  }

  @Test
  void failsWhenPetIdIsEmpty() {

    ViewPetDetailsDataAccessInterface dao =
            petId -> {
              fail("DAO should not be called.");
              return null;
            };

    FakePresenter presenter = new FakePresenter();

    ViewPetDetailsInteractor interactor =
            new ViewPetDetailsInteractor(dao, presenter);

    interactor.execute(
            new ViewPetDetailsInputData(""));

    assertEquals(
            "Invalid pet ID.",
            presenter.errorMessage);
  }

  @Test
  void failsWhenApiConnectionFails() {

    ViewPetDetailsDataAccessInterface dao =
            petId -> {
              throw new IllegalStateException(
                      "Connection failed");
            };

    FakePresenter presenter = new FakePresenter();

    ViewPetDetailsInteractor interactor =
            new ViewPetDetailsInteractor(dao, presenter);

    interactor.execute(
            new ViewPetDetailsInputData("TEST-PET-001"));

    assertNull(presenter.outputData);

    assertEquals(
            "Unable to load pet details. Please try again.",
            presenter.errorMessage);
  }

  @Test
  void passesCorrectPetIdToDao() {

    ViewPetDetailsDataAccessInterface dao =
            petId -> {
              assertEquals("TEST-PET-001", petId);
              return mockPet;
            };

    FakePresenter presenter = new FakePresenter();

    ViewPetDetailsInteractor interactor =
            new ViewPetDetailsInteractor(dao, presenter);

    interactor.execute(
            new ViewPetDetailsInputData(" TEST-PET-001 "));

    assertNotNull(presenter.outputData);
  }
}
