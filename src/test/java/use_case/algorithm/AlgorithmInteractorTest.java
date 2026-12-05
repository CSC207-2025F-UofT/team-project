package use_case.algorithm;

import entity.Category;
import entity.ClothingItem;
import entity.WeatherData;
import entity.user.UserSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link AlgorithmInteractor} using fake data access,
 * weather gateway, presenter, and real {@link UserSession}, {@link WeatherData},
 * {@link RandomMethod}, and {@link PersonalizedMethod}.
 */
class AlgorithmInteractorTest {

    private FakeAlgorithmDataAccess closetData;
    private FakeWeatherDataAccess weatherDataAccess;
    private FakeAlgorithmPresenter presenter;
    private UserSession userSession;
    private AlgorithmInteractor interactor;

    @BeforeEach
    void setUp() {
        closetData = new FakeAlgorithmDataAccess();
        weatherDataAccess = new FakeWeatherDataAccess();
        presenter = new FakeAlgorithmPresenter();
        userSession = new UserSession();
        interactor = new AlgorithmInteractor(
                closetData,
                weatherDataAccess,
                presenter,
                new RandomMethod(),
                new PersonalizedMethod(),
                userSession
        );
    }

    // ---------- Fake Clothing Items ----------

    private static List<ClothingItem> standardCloset() {
        return Arrays.asList(
                new ClothingItem(
                        "c001", "Crisp White Tee", Category.TOP, "T-shirt",
                        "White", "Casual", false, Arrays.asList(0, 1, 2, 3, 4),
                        "data/images/test/c001.png"
                ),
                new ClothingItem(
                        "c002", "Charcoal Knit Top", Category.TOP, "Long-sleeved shirt",
                        "Black", "Casual", false, Arrays.asList(-3, -2, -1, 0, 1),
                        "data/images/test/c002.png"
                ),
                new ClothingItem(
                        "c003", "Oatmeal Cardigan", Category.TOP, "Cardigan",
                        "Beige", "Casual", true, Arrays.asList(-5, -4, -3, -2, -1),
                        "data/images/test/c003.png"
                ),
                new ClothingItem(
                        "c004", "Indigo Straight Jeans", Category.BOTTOM, "Jeans",
                        "Blue", "Casual", false, Arrays.asList(-4, -3, -2, -1, 0, 1, 2),
                        "data/images/test/c004.png"
                ),
                new ClothingItem(
                        "c005", "Black Tailored Pants", Category.BOTTOM, "Trousers",
                        "Black", "Casual", false, Arrays.asList(-5, -4, -3, -2, -1, 0),
                        "data/images/test/c005.png"
                ),
                new ClothingItem(
                        "c006", "Rose Midi Dress", Category.TOP, "Dress",
                        "Pink", "Feminine", false, Arrays.asList(1, 2, 3, 4, 5),
                        "data/images/test/c006.png"
                ),
                new ClothingItem(
                "c007", "Blush Silk Blouse", Category.TOP, "Blouse",
                "Pink", "Feminine", false, Arrays.asList(0, 1, 2, 3),
                "data/images/test/c007.png"
                ),
                new ClothingItem(
                        "c008", "Cream Pleated Skirt", Category.BOTTOM, "Skirt",
                        "Beige", "Feminine", false, Arrays.asList(1, 2, 3, 4),
                        "data/images/test/c008.png"
                ),
                new ClothingItem(
                        "c009", "Olive Utility Jacket", Category.TOP, "Jacket",
                        "Green", "Streetwear", true, Arrays.asList(-6, -5, -4, -3, -2),
                        "data/images/test/c009.png"
                ),
                new ClothingItem(
                        "c010", "Ash Grey Hoodie", Category.TOP, "Hoodie",
                        "Grey", "Streetwear", false, Arrays.asList(-3, -2, -1, 0, 1),
                        "data/images/test/c010.png"
                ),
                new ClothingItem(
                        "c011", "Cargo Joggers", Category.BOTTOM, "Joggers",
                        "Black", "Streetwear", false, Arrays.asList(-3, -2, -1, 0, 1),
                        "data/images/test/c011.png"
                ),
                new ClothingItem(
                        "c012", "Hot Coral Tank", Category.TOP, "Tank top",
                        "Red", "Summer", false, Arrays.asList(4, 5, 6, 7),
                        "data/images/test/c012.png"
                )
        );
    }

    private static List<ClothingItem> dressOnlyCloset() {
        return Arrays.asList(
                new ClothingItem(
                        "d001", "Wrap Midi Dress", Category.TOP, "Dress",
                        "Navy", "Chic", false, Arrays.asList(-1, 0, 1, 2, 3),
                        "data/images/test/d001.png"
                ),
                new ClothingItem(
                        "d002", "Linen Sundress", Category.TOP, "Dress",
                        "White", "Chic", false, Arrays.asList(2, 3, 4, 5),
                        "data/images/test/d002.png"
                )
        );
    }

    // ---------- Regular Path & Strategy Tests ----------

    @Test
    void personalizedSelectionSucceedsWithMatchingColors() {
        closetData.setItems("sofia", standardCloset());
        weatherDataAccess.nextWeather = new WeatherData(12.0, "Clear");

        AlgorithmInputData input = new AlgorithmInputData(
                false,
                "sofia",
                "Casual",
                "Black",
                "Black",
                "no",
                "M5S1A1",
                "CA"
        );

        interactor.execute(input);

        assertNull(presenter.errorMessage);
        assertNotNull(presenter.successOutput);
        assertFalse(presenter.successOutput.getItems().isEmpty());
        assertEquals("Outfit generated for Clear (12.0°C).", presenter.successOutput.getMessage());
    }

    @Test
    void styleWithTwoOrMoreItemsSucceeds() {
        closetData.setItems("sofia", standardCloset());
        // 16°C -> warmth levels [0, 2]; c006 has 1,2,3,4,5; c007 has 0,1,2,3; c008 has 1,2,3,4 -> c007 + c008 share level 2
        weatherDataAccess.nextWeather = new WeatherData(16.0, "Sunny");

        AlgorithmInputData input = new AlgorithmInputData(
                false,
                "sofia",
                "Feminine",
                "Pink",
                "Beige",
                "No"
        );

        interactor.execute(input);

        assertNull(presenter.errorMessage);
        assertNotNull(presenter.successOutput);
        assertEquals(2, presenter.successOutput.getItems().size());
    }

    @Test
    void caseInsensitiveStyleAndColorStillMatch() {
        closetData.setItems("sofia", standardCloset());
        weatherDataAccess.nextWeather = new WeatherData(12.0, "Clear");

        AlgorithmInputData input = new AlgorithmInputData(
                false,
                "sofia",
                "cAsUaL",
                "bLaCk",
                "bLuE",
                "NO"
        );

        interactor.execute(input);

        assertNull(presenter.errorMessage);
        assertNotNull(presenter.successOutput);
        assertFalse(presenter.successOutput.getItems().isEmpty());
    }

    @Test
    void noLayerPreferenceExcludesLayerItemsFromOutfit() {
        closetData.setItems("sofia", standardCloset());
        weatherDataAccess.nextWeather = new WeatherData(6.0, "Breeze");

        AlgorithmInputData input = new AlgorithmInputData(
                false,
                "sofia",
                "Streetwear",
                "Any",
                "Any",
                "No"
        );

        interactor.execute(input);

        assertNull(presenter.errorMessage);
        assertNotNull(presenter.successOutput);
        assertEquals(2, presenter.successOutput.getItems().size());
    }

    @Test
    void randomModeSucceedsWhenExplicitlyEnabled() {
        closetData.setItems("sofia", standardCloset());
        weatherDataAccess.nextWeather = new WeatherData(10.0, "Clouds");

        AlgorithmInputData input = new AlgorithmInputData(
                true,
                "sofia",
                null,
                null,
                null,
                "Either",
                "M5S1A1",
                "CA"
        );

        interactor.execute(input);

        assertNull(presenter.errorMessage);
        assertNotNull(presenter.successOutput);
        assertFalse(presenter.successOutput.getItems().isEmpty());
    }

    @Test
    void unspecifiedPreferencesFallBackToRandomModeAndSucceed() {
        closetData.setItems("sofia", standardCloset());
        weatherDataAccess.nextWeather = new WeatherData(12.0, "Clear");

        AlgorithmInputData input = new AlgorithmInputData(
                false,
                "sofia",
                "Choose!",
                "Choose Top!",
                "Choose Bottom!",
                "Choose for me ;p",
                "M5S1A1",
                "CA"
        );

        interactor.execute(input);

        assertTrue(input.isRandomMode());
        assertNull(presenter.errorMessage);
        assertNotNull(presenter.successOutput);
        assertFalse(presenter.successOutput.getItems().isEmpty());
    }

    @Test
    void requiredLayerPreferenceIncludesLayerItemInOutfit() {
        closetData.setItems("sofia", standardCloset());
        // ~6°C -> level -2, 0; c003 has -2, c002 has -2, c004/c005 have -2
        weatherDataAccess.nextWeather = new WeatherData(6.0, "Windy");

        AlgorithmInputData input = new AlgorithmInputData(
                false,
                "sofia",
                "Casual",
                "Any",
                "Any",
                "Yes",
                "M5S1A1",
                "CA"
        );

        interactor.execute(input);

        assertNull(presenter.errorMessage);
        assertNotNull(presenter.successOutput);
        assertEquals(3, presenter.successOutput.getItems().size());
    }

    @Test
    void dressCanBeSelectedWithoutBottomItem() {
        closetData.setItems("sofia", dressOnlyCloset());
        weatherDataAccess.nextWeather = new WeatherData(14.0, "Clear");

        AlgorithmInputData input = new AlgorithmInputData(
                false,
                "sofia",
                "Chic",
                "Any",
                "Any",
                "no"
        );

        interactor.execute(input);

        assertNull(presenter.errorMessage);
        assertNotNull(presenter.successOutput);
        assertEquals(1, presenter.successOutput.getItems().size());
    }

    @Test
    void fallsBackToLoggedInUserSessionUsernameWhenInputUsernameBlank() {
        userSession.login("sofia");
        closetData.setItems("sofia", standardCloset());
        weatherDataAccess.nextWeather = new WeatherData(12.0, "Clear");

        AlgorithmInputData input = new AlgorithmInputData(
                true,
                "  ",
                null,
                null,
                null,
                "Either"
        );

        interactor.execute(input);

        assertNull(presenter.errorMessage);
        assertNotNull(presenter.successOutput);
        assertFalse(presenter.successOutput.getItems().isEmpty());
    }

    // ---------- Boundary & Failure Cases ----------

    @Test
    void nullInputDataFails() {
        interactor.execute(null);

        assertNull(presenter.successOutput);
        assertEquals("Could not read outfit request. Please try again.", presenter.errorMessage);
    }

    @Test
    void missingUsernameInBothInputAndLoggedOutSessionFails() {
        userSession.logout();
        weatherDataAccess.nextWeather = new WeatherData(12.0, "Clear");

        AlgorithmInputData input = new AlgorithmInputData(
                true,
                null,
                null,
                null,
                null,
                "Either"
        );

        interactor.execute(input);

        assertNull(presenter.successOutput);
        assertEquals("Could not determine active user. Please log in again.", presenter.errorMessage);
    }

    @Test
    void nullWeatherResponseFails() {
        closetData.setItems("sofia", standardCloset());
        weatherDataAccess.nextWeather = null;

        AlgorithmInputData input = new AlgorithmInputData(
                false,
                "sofia",
                "Casual",
                "Black",
                "Blue",
                "no",
                "00000",
                "XX"
        );

        interactor.execute(input);

        assertNull(presenter.successOutput);
        assertEquals("Could not retrieve current weather data. Please try again.", presenter.errorMessage);
    }

    @Test
    void emptyClosetFails() {
        closetData.setItems("empty_user", Collections.emptyList());
        weatherDataAccess.nextWeather = new WeatherData(15.0, "Clear");

        AlgorithmInputData input = new AlgorithmInputData(
                false,
                "empty_user",
                "Casual",
                "Black",
                "Blue",
                "no"
        );

        interactor.execute(input);

        assertNull(presenter.successOutput);
        assertEquals("Can't style you: your closet has no items yet.", presenter.errorMessage);
    }

    @Test
    void fewerThanTwoItemsInSelectedStyleFails() {
        closetData.setItems("sofia", standardCloset());
        weatherDataAccess.nextWeather = new WeatherData(14.0, "Clear");

        AlgorithmInputData input = new AlgorithmInputData(
                false,
                "sofia",
                "Summer",
                "Pink",
                "Any",
                "no"
        );

        interactor.execute(input);

        assertNull(presenter.successOutput);
        assertEquals(
                "Can't style you with the selected style. Try another style or add more items.",
                presenter.errorMessage
        );
    }

    @Test
    void noCandidateOutfitsForLayerPreferenceFails() {
        List<ClothingItem> noLayersCloset = Arrays.asList(
                new ClothingItem("t1", "Tee", Category.TOP, "T-shirt",
                        "White", "Casual", false, Arrays.asList(0, 1, 2), "img/t1.png"),
                new ClothingItem("b1", "Jeans", Category.BOTTOM, "Jeans",
                        "Blue", "Casual", false, Arrays.asList(0, 1, 2), "img/b1.png")
        );
        closetData.setItems("sofia", noLayersCloset);
        weatherDataAccess.nextWeather = new WeatherData(10.0, "Clear");

        AlgorithmInputData input = new AlgorithmInputData(
                false,
                "sofia",
                "Casual",
                "White",
                "Blue",
                "Yes"
        );

        interactor.execute(input);

        assertNull(presenter.successOutput);
        assertEquals(
                "Can't style you for today's weather with these preferences.",
                presenter.errorMessage
        );
    }

    @Test
    void missingZipAndCountryUsesDefaultsAndSucceeds() {
        closetData.setItems("sofia", standardCloset());
        weatherDataAccess.nextWeather = new WeatherData(12.0, "Clear");

        AlgorithmInputData input = new AlgorithmInputData(
                true,
                "sofia",
                null,
                null,
                null,
                "Either"
        );

        interactor.execute(input);

        assertEquals("14853", weatherDataAccess.lastZipCode);
        assertEquals("US", weatherDataAccess.lastCountryCode);
        assertNull(presenter.errorMessage);
        assertNotNull(presenter.successOutput);
    }

    @Test
    void extremeColdAndExtremeHeatBoundariesDoNotCrash() {
        closetData.setItems("sofia", standardCloset());

        weatherDataAccess.nextWeather = new WeatherData(-25.0, "Snow");
        interactor.execute(new AlgorithmInputData(
                true, "sofia", null, null, null, "Either"
        ));
        assertTrue(presenter.successOutput != null || presenter.errorMessage != null);

        presenter.successOutput = null;
        presenter.errorMessage = null;

        weatherDataAccess.nextWeather = new WeatherData(38.0, "Clear");
        interactor.execute(new AlgorithmInputData(
                true, "sofia", null, null, null, "Either"
        ));
        assertTrue(presenter.successOutput != null || presenter.errorMessage != null);
    }

    @Test
    void extremeColdFallsBackToWarmestAvailableOutfit() {
        closetData.setItems("sofia", standardCloset());
        weatherDataAccess.nextWeather = new WeatherData(-25.0, "Snow");

        AlgorithmInputData input = new AlgorithmInputData(
                true,
                "sofia",
                null,
                null,
                null,
                "Either"
        );

        interactor.execute(input);

        assertNull(presenter.errorMessage);
        assertNotNull(presenter.successOutput);
        assertFalse(presenter.successOutput.getItems().isEmpty());
    }

    @Test
    void extremeHeatFallsBackToCoolestAvailableOutfit() {
        closetData.setItems("sofia", standardCloset());
        weatherDataAccess.nextWeather = new WeatherData(38.0, "Clear");

        AlgorithmInputData input = new AlgorithmInputData(
                true,
                "sofia",
                null,
                null,
                null,
                "Either"
        );

        interactor.execute(input);

        assertNull(presenter.errorMessage);
        assertNotNull(presenter.successOutput);
        assertFalse(presenter.successOutput.getItems().isEmpty());
    }

    @Test
    void singleItemInRequestedStyleFailsStyleThreshold() {
        List<ClothingItem> singleStyleItem = Arrays.asList(
                new ClothingItem("s1", "Solo Jacket", Category.TOP, "Jacket",
                        "Black", "Formal", true, Arrays.asList(0, 1, 2), "img/s1.png"),
                new ClothingItem("t1", "Casual Tee", Category.TOP, "T-shirt",
                        "White", "Casual", false, Arrays.asList(0, 1, 2), "img/t1.png"),
                new ClothingItem("b1", "Casual Jeans", Category.BOTTOM, "Jeans",
                        "Blue", "Casual", false, Arrays.asList(0, 1, 2), "img/b1.png")
        );
        closetData.setItems("sofia", singleStyleItem);
        weatherDataAccess.nextWeather = new WeatherData(12.0, "Clear");

        AlgorithmInputData input = new AlgorithmInputData(
                false,
                "sofia",
                "Formal",
                "Black",
                "Any",
                "no"
        );

        interactor.execute(input);

        assertNull(presenter.successOutput);
        assertEquals(
                "Can't style you with the selected style. Try another style or add more items.",
                presenter.errorMessage
        );
    }

    // ---------- Fakes ----------

    private static class FakeAlgorithmDataAccess implements AlgorithmDataAccessInterface {
        private final Map<String, List<ClothingItem>> itemsByUser = new HashMap<>();

        void setItems(String username, List<ClothingItem> items) {
            itemsByUser.put(username, new ArrayList<>(items));
        }

        @Override
        public List<ClothingItem> getAllItems(String username) {
            return new ArrayList<>(itemsByUser.getOrDefault(username, Collections.emptyList()));
        }

        @Override
        public ClothingItem getItemById(String username, String itemId) {
            for (ClothingItem item : itemsByUser.getOrDefault(username, Collections.emptyList())) {
                if (item.getId().equals(itemId)) {
                    return item;
                }
            }
            return null;
        }
    }

    private static class FakeWeatherDataAccess implements WeatherDataAccessInterface {
        private WeatherData nextWeather;
        private String lastZipCode;
        private String lastCountryCode;

        @Override
        public WeatherData getWeather(String zipCode, String countryCode) {
            this.lastZipCode = zipCode;
            this.lastCountryCode = countryCode;
            return nextWeather;
        }
    }

    private static class FakeAlgorithmPresenter implements AlgorithmOutputBoundary {
        private AlgorithmOutputData successOutput;
        private String errorMessage;

        @Override
        public void prepareSuccessView(AlgorithmOutputData outputData) {
            this.successOutput = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
