package use_case.export_stats;

import static org.junit.jupiter.api.Assertions.*;

import entities.Dish;
import entities.DishStamp;
import entities.Passport;
import entities.PlaceType;
import entities.User;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;
import use_case.view_profile.ViewProfileCountryDataAccessInterface;
import use_case.view_profile.ViewProfileOutputData;

/**
 * Tests for the Export Stats use case. A fake exporter stands in for the PNG code, so no real image
 * files are written.
 */
class ExportStatsInteractorTest {

    /** A fake presenter that records what the interactor told it. */
    private static class FakePresenter implements ExportStatsOutputBoundary {
        private String savedPath;
        private String error;

        @Override
        public void prepareSuccessView(ExportStatsOutputData outputData) {
            savedPath = outputData.getFilePath();
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    /** A fake exporter that records what it was asked to save, or fails if told to. */
    private static class FakeExporter implements StatsImageExporter {
        private ViewProfileOutputData exportedStats;
        private String exportedPath;
        private boolean fail;

        @Override
        public void export(ViewProfileOutputData stats, String filePath) throws IOException {
            if (fail) {
                throw new IOException("Can't write here");
            }
            exportedStats = stats;
            exportedPath = filePath;
        }
    }

    private static class FakeCountries implements ViewProfileCountryDataAccessInterface {
        @Override
        public Map<String, String> getCountryNamesByCode() {
            return Map.of("JPN", "Japan", "ITA", "Italy");
        }

        @Override
        public Map<String, String> getRegionByCode() {
            return Map.of("JPN", "Asia", "ITA", "Europe");
        }
    }

    private final User arnab = new User("user-1", "arnab", "pw");
    private final Passport passport = new Passport("user-1");
    private final FakePresenter presenter = new FakePresenter();
    private final FakeExporter exporter = new FakeExporter();
    private final ExportStatsInteractor interactor =
            new ExportStatsInteractor(
                    username -> "arnab".equals(username) ? arnab : null,
                    userId -> passport,
                    new FakeCountries(),
                    exporter,
                    presenter);

    private void stampSushi() {
        final Dish sushi = new Dish("1", "Sushi", "JPN", null, null, null, false);
        passport.addStamp(
                new DishStamp(
                        "stamp-1",
                        sushi,
                        LocalDate.of(2026, 11, 1),
                        PlaceType.HOME,
                        5,
                        null,
                        null));
    }

    @Test
    void successExportsTheStats() {
        stampSushi();

        interactor.execute(new ExportStatsInputData("arnab", "/tmp/card.png"));

        assertEquals("/tmp/card.png", presenter.savedPath);
        assertNull(presenter.error);
        assertEquals("/tmp/card.png", exporter.exportedPath);
        assertEquals("arnab", exporter.exportedStats.getUsername());
        assertEquals(1, exporter.exportedStats.getCountriesTried());
        assertEquals(2, exporter.exportedStats.getTotalCountries());
    }

    @Test
    void addsPngWhenTheNameHasNoExtension() {
        stampSushi();

        interactor.execute(new ExportStatsInputData("arnab", "/tmp/card"));

        assertEquals("/tmp/card.png", exporter.exportedPath);
        assertEquals("/tmp/card.png", presenter.savedPath);
    }

    @Test
    void keepsPngInAnyCase() {
        stampSushi();

        interactor.execute(new ExportStatsInputData("arnab", "/tmp/card.PNG"));

        assertEquals("/tmp/card.PNG", exporter.exportedPath);
    }

    @Test
    void noStampsMeansNothingToExport() {
        interactor.execute(new ExportStatsInputData("arnab", "/tmp/card.png"));

        assertEquals("Stamp a dish first, then you can export your stats.", presenter.error);
        assertNull(exporter.exportedPath);
    }

    @Test
    void imageThatCantBeSavedShowsAnError() {
        stampSushi();
        exporter.fail = true;

        interactor.execute(new ExportStatsInputData("arnab", "/no/such/folder/card.png"));

        assertEquals("Couldn't save the image. Try a different folder.", presenter.error);
        assertNull(presenter.savedPath);
    }

    @Test
    void unknownUserFails() {
        interactor.execute(new ExportStatsInputData("nobody", "/tmp/card.png"));

        assertEquals("Could not find your account. Please log in again.", presenter.error);
        assertNull(exporter.exportedPath);
    }
}
