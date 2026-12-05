package use_case.view_library_map;

import data_access.LibraryLocationDataAccessObject;
import entity.Library;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ViewLibraryMapInteractorTest {

    private RecordingPresenter presenter;
    private LibraryLocationDataAccessObject dao;
    private ViewLibraryMapInteractor interactor;

    @BeforeEach
    void setUp() {
        presenter = new RecordingPresenter();
        dao = new LibraryLocationDataAccessObject();
        interactor = new ViewLibraryMapInteractor(presenter, dao);
    }

    private static class RecordingPresenter
            implements ViewLibraryMapOutputBoundary {

        private ViewLibraryMapOutputData outputData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(
                ViewLibraryMapOutputData outputData) {
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }

    @Test
    void returnsCorrectMatchedLibrary() {
        interactor.execute(
                new ViewLibraryMapInputData(Library.ROBARTS.name()));

        assertNotNull(presenter.outputData);
        assertEquals(Library.ROBARTS.name(),
                presenter.outputData.getMatchedLocation().libraryId());
        assertNull(presenter.errorMessage);
    }

    @Test
    void returnsAllSixLibraries() {
        interactor.execute(
                new ViewLibraryMapInputData(Library.EMMANUEL.name()));

        assertEquals(6,
                presenter.outputData.getAllLocations().size());
    }

    @Test
    void supportsEveryLibrary() {
        for (Library library : Library.values()) {
            interactor.execute(
                    new ViewLibraryMapInputData(library.name()));

            assertNotNull(presenter.outputData);
            assertEquals(library.name(),
                    presenter.outputData.getMatchedLocation().libraryId());
            assertNull(presenter.errorMessage);
        }
    }

    @Test
    void matchedLocationIsIncludedInAllLocations() {
        interactor.execute(
                new ViewLibraryMapInputData(Library.GRAHAM.name()));

        assertTrue(presenter.outputData.getAllLocations()
                .contains(presenter.outputData.getMatchedLocation()));
    }

    @Test
    void rejectsNullLibrary() {
        interactor.execute(new ViewLibraryMapInputData(null));

        assertEquals("No matched library found.",
                presenter.errorMessage);
        assertNull(presenter.outputData);
    }

    @Test
    void rejectsNullInput() {
        interactor.execute(null);

        assertEquals("No matched library found.",
                presenter.errorMessage);
        assertNull(presenter.outputData);
    }

    @Test
    void handlesMissingLocation() {
        LibraryLocationDataAccessInterface emptyDao =
                new LibraryLocationDataAccessInterface() {

                    @Override
                    public LibraryLocationData findByLibrary(String libraryId) {
                        return null;
                    }

                    @Override
                    public List<LibraryLocationData> getAllLocations() {
                        return List.of();
                    }
                };

        ViewLibraryMapInteractor missingLocationInteractor =
                new ViewLibraryMapInteractor(presenter, emptyDao);

        missingLocationInteractor.execute(
                new ViewLibraryMapInputData(Library.ROBARTS.name()));

        assertEquals("Library location could not be found.",
                presenter.errorMessage);
        assertNull(presenter.outputData);
    }
}
