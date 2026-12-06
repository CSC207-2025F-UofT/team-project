package use_case.filter_pets;

import entity.Pet;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FilterPetsInteractorTest {

    @Test
    // when no filter is selected, return all & checks if breed list is retrieved properly
    void noFiltersReturnsAllAndDistinctBreeds() {
        List<Pet> pets = List.of(
                // sample data with space before & after breed, and breed written in lowercase
                new Pet("001", "name A", " Golden Retriever ", "Male", true, 3, 28.0, ""),
                new Pet("002", "name B", "Poodle", "Female", false, 1, 6.0, ""),
                new Pet("003", "name C", "golden retriever", "Male", true, 7, 15.0, "")
        );

        FilterPetsDataAccessInterface dao = () -> pets; // dao for testing, return list pets when called
        RecordPresenter presenter = new RecordPresenter();
        FilterPetsInteractor interactor = new FilterPetsInteractor(dao, presenter);
        // setting the filter input as the default
        interactor.execute(new FilterPetsInputData("Breed", "Size", "Age", "Gender"));

        // we expect it to be successful scenario
        assertNull(presenter.failMessage); // so prepareFailView is not called and failMessage should be null
        assertNotNull(presenter.successData); // prepareSuccessView is expected to be called so success data shouldn't be null
        // 3 pets are retrieved since no filter is selected
        assertEquals(3, presenter.successData.getFilteredPets().size());
        // check if breed strings are trimmed and normalized
        assertEquals(List.of("Golden Retriever", "Poodle", "golden retriever"),
                presenter.successData.getAvailableBreeds());
    }

    @Test
    // when multiple filters are selected. checks if only the matching pets are returned.
    void selectedFiltersMatchExpectedPets() {
        List<Pet> pets = List.of(
                new Pet("1", "Dog A", "Poodle", "Female", true, 3, 5.0, ""), // small
                new Pet("2", "Dog B", "Poodle", "Female", true, 3, 14.0, ""), // this is the matching pet
                new Pet("3", "Dog C", "Poodle", "Female", false, 9, 16.0, ""), // senior
                new Pet("4", "Dog D", "Husky", "Male", true, 3, 27.0, "") // different breed
        );
        FilterPetsDataAccessInterface dao = () -> pets;
        RecordPresenter presenter = new RecordPresenter();
        FilterPetsInteractor interactor = new FilterPetsInteractor(dao, presenter);
        // setting specific filter inputs
        // breed should be poodle, size should be medium (10 <= weight < 25), ageGroup should be adult (1 < age < 7), gender should be female
        interactor.execute(new FilterPetsInputData("poodle", "medium", "adult", "female"));

        assertNull(presenter.failMessage);
        assertNotNull(presenter.successData);
        assertEquals(1, presenter.successData.getFilteredPets().size()); // only one matching pet
        assertEquals("Dog B", presenter.successData.getFilteredPets().get(0).getName()); // the matching pet is Dog B
    }

    private static class RecordPresenter implements FilterPetsOutputBoundary {
        FilterPetsOutputData successData;
        String failMessage;

        @Override
        public void prepareSuccessView(FilterPetsOutputData outputData) {
            this.successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.failMessage = errorMessage;
        }
    }
}