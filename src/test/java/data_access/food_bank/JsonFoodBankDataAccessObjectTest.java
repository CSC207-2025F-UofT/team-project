package data_access.food_bank;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import entity.FoodItem;
import entity.NutritionTotals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import use_case.food_bank.FoodBankLookupDataAccessInterface;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.CharacterCodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonFoodBankDataAccessObjectTest {

    private static final String BANANA_RECORD = "{\"id\":\"food-001\",\"name\":\"Banana\","
            + "\"calories\":89.0,\"protein\":1.1,\"carbs\":22.8,\"fat\":0.3}";
    private static final String RICE_RECORD = "{\"id\":\"food-002\",\"name\":\"Rice\","
            + "\"calories\":130.0,\"protein\":2.7,\"carbs\":28.0,\"fat\":0.4}";

    @TempDir
    Path directory;

    @Test
    void missingFileStartsEmptyWithoutCreatingFile() throws IOException {
        JsonFoodBankDataAccessObject dao = new JsonFoodBankDataAccessObject(file());

        assertTrue(dao.getAllFoods().isEmpty());
        assertFalse(Files.exists(file()));
    }

    @Test
    void loadsAllFoodsWithoutRewritingTheFile() throws IOException {
        Files.writeString(file(), "{\n  \"foods\": [" + BANANA_RECORD + ",\n"
                + RICE_RECORD + "],\n  \"schemaVersion\": 1\n}\n");
        byte[] original = Files.readAllBytes(file());

        JsonFoodBankDataAccessObject dao = new JsonFoodBankDataAccessObject(file());

        assertEquals(2, dao.getAllFoods().size());
        assertFood(banana(), dao.getFoodById("food-001"));
        assertFood(rice(), dao.getFoodById("food-002"));
        assertFileUnchanged(original);
    }

    @Test
    void loadsAnEmptyFoodBankWithoutRewritingTheFile() throws IOException {
        Files.writeString(file(), "{ \"schemaVersion\": 1, \"foods\": [] }\n");
        byte[] original = Files.readAllBytes(file());

        JsonFoodBankDataAccessObject dao = new JsonFoodBankDataAccessObject(file());

        assertTrue(dao.getAllFoods().isEmpty());
        assertFileUnchanged(original);
    }

    @Test
    void addWritesVersionedJsonWithPer100GramValuesAndSurvivesReload() throws IOException {
        JsonFoodBankDataAccessObject dao = new JsonFoodBankDataAccessObject(file());
        FoodItem food = banana();

        dao.addFood(food);

        JsonObject document = readDocument();
        assertEquals(1, document.get("schemaVersion").getAsInt());
        assertTrue(document.get("foods").isJsonArray());
        JsonArray records = document.getAsJsonArray("foods");
        assertEquals(1, records.size());
        JsonObject record = records.get(0).getAsJsonObject();
        assertEquals(JsonParser.parseString(BANANA_RECORD), record);
        assertFood(food, dao.getFoodById(food.getId()));
        assertFood(food, new JsonFoodBankDataAccessObject(file()).getFoodById(food.getId()));
    }

    @Test
    void duplicateIdIsRejectedWithoutOverwritingTheFile() throws IOException {
        JsonFoodBankDataAccessObject dao = populatedDao();
        byte[] original = Files.readAllBytes(file());
        FoodItem duplicate = new FoodItem("food-001", "Pear", rice().getNutritionPer100g());

        assertThrows(IllegalArgumentException.class, () -> dao.addFood(duplicate));

        assertOriginalFoods(dao, original);
    }

    @ParameterizedTest
    @ValueSource(strings = {"bANANA", "  Banana  ", "\tBANANA "})
    void duplicateNormalizedNameIsRejectedWithoutOverwritingTheFile(String name)
            throws IOException {
        JsonFoodBankDataAccessObject dao = populatedDao();
        byte[] original = Files.readAllBytes(file());
        FoodItem duplicate = new FoodItem("food-003", name, banana().getNutritionPer100g());

        assertThrows(IllegalArgumentException.class, () -> dao.addFood(duplicate));

        assertOriginalFoods(dao, original);
    }

    @Test
    void nullAdditionIsRejectedWithoutOverwritingTheFile() throws IOException {
        JsonFoodBankDataAccessObject dao = populatedDao();
        byte[] original = Files.readAllBytes(file());

        assertThrows(IllegalArgumentException.class, () -> dao.addFood(null));

        assertOriginalFoods(dao, original);
    }

    @Test
    void editPersistsUpdatedValuesUnderTheSameId() throws IOException {
        JsonFoodBankDataAccessObject dao = populatedDao();
        FoodItem updated = new FoodItem("food-001", "Ripe banana",
                new NutritionTotals(91.5, 1.2, 23.5, 0.5));

        dao.updateFood(updated);

        JsonFoodBankDataAccessObject reloaded = new JsonFoodBankDataAccessObject(file());
        assertEquals(2, reloaded.getAllFoods().size());
        assertFood(updated, dao.getFoodById("food-001"));
        assertFood(updated, reloaded.getFoodById("food-001"));
        assertFood(rice(), reloaded.getFoodById("food-002"));
    }

    @Test
    void editAllowsCapitalizationChangesToTheSameFood() throws IOException {
        JsonFoodBankDataAccessObject dao = populatedDao();
        FoodItem updated = new FoodItem("food-001", "BANANA", banana().getNutritionPer100g());

        dao.updateFood(updated);

        assertFood(updated, new JsonFoodBankDataAccessObject(file()).getFoodById("food-001"));
    }

    @Test
    void editRejectsAnotherFoodsNormalizedNameWithoutOverwritingTheFile() throws IOException {
        JsonFoodBankDataAccessObject dao = populatedDao();
        byte[] original = Files.readAllBytes(file());
        FoodItem updated = new FoodItem("food-001", "  rIcE  ", banana().getNutritionPer100g());

        assertThrows(IllegalArgumentException.class, () -> dao.updateFood(updated));

        assertOriginalFoods(dao, original);
    }

    @Test
    void editRejectsUnknownIdWithoutOverwritingTheFile() throws IOException {
        JsonFoodBankDataAccessObject dao = populatedDao();
        byte[] original = Files.readAllBytes(file());
        FoodItem unknown = new FoodItem("missing", "Pear", banana().getNutritionPer100g());

        assertThrows(IllegalArgumentException.class, () -> dao.updateFood(unknown));

        assertOriginalFoods(dao, original);
    }

    @Test
    void deleteRemovesOnlyTheRequestedFoodAndSurvivesReload() throws IOException {
        JsonFoodBankDataAccessObject dao = populatedDao();

        dao.deleteFood("food-001");

        assertNull(dao.getFoodById("food-001"));
        JsonArray records = readDocument().getAsJsonArray("foods");
        assertEquals(1, records.size());
        assertEquals(JsonParser.parseString(RICE_RECORD), records.get(0));
        JsonFoodBankDataAccessObject reloaded = new JsonFoodBankDataAccessObject(file());
        assertNull(reloaded.getFoodById("food-001"));
        assertFood(rice(), reloaded.getFoodById("food-002"));
    }

    @Test
    void deleteRejectsUnknownIdWithoutOverwritingTheFile() throws IOException {
        JsonFoodBankDataAccessObject dao = populatedDao();
        byte[] original = Files.readAllBytes(file());

        assertThrows(IllegalArgumentException.class, () -> dao.deleteFood("missing"));

        assertOriginalFoods(dao, original);
    }

    @Test
    void sharedLookupReturnsFoodByIdAndAnIndependentCopyOfAllFoods() throws IOException {
        JsonFoodBankDataAccessObject dao = populatedDao();
        byte[] original = Files.readAllBytes(file());
        FoodBankLookupDataAccessInterface lookup = assertInstanceOf(FoodBankLookupDataAccessInterface.class, dao);

        assertFood(banana(), lookup.getFoodById("food-001"));
        assertNull(lookup.getFoodById("missing"));
        List<FoodItem> allFoods = lookup.getAllFoods();
        assertEquals(2, allFoods.size());
        assertEquals(Set.of("food-001", "food-002"),
                allFoods.stream().map(FoodItem::getId).collect(Collectors.toSet()));
        allFoods.clear();
        assertEquals(2, lookup.getAllFoods().size());
        assertTrue(dao.existsById("food-002"));
        assertFalse(dao.existsById("missing"));
        assertTrue(dao.existsByName("  BANANA  "));
        assertFalse(dao.existsByName(null));
        assertFalse(dao.existsByNameExcludingId("banana", "food-001"));
        assertTrue(dao.existsByNameExcludingId("banana", "food-002"));
        assertFileUnchanged(original);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidDocuments")
    void invalidJsonIsRejectedWithoutOverwritingTheFile(String scenario, String document)
            throws IOException {
        Files.writeString(file(), document);
        byte[] original = Files.readAllBytes(file());

        assertThrows(IOException.class, () -> new JsonFoodBankDataAccessObject(file()), scenario);

        assertFileUnchanged(original);
    }

    @Test
    void failedDiskWriteIsReportedAndPreservesTheCommittedSnapshot() throws IOException {
        JsonFoodBankDataAccessObject dao = populatedDao();
        byte[] original = Files.readAllBytes(file());
        // An unpaired surrogate is legal in a Java string but cannot be written as UTF-8.
        String unencodableName = "Pear " + Character.MIN_HIGH_SURROGATE;
        FoodItem updated = new FoodItem("food-001", unencodableName, rice().getNutritionPer100g());

        UncheckedIOException failure = assertThrows(UncheckedIOException.class,
                () -> dao.updateFood(updated));

        assertInstanceOf(CharacterCodingException.class, failure.getCause());
        assertOriginalFoods(dao, original);
        assertFood(banana(), new JsonFoodBankDataAccessObject(file()).getFoodById("food-001"));
        try (Stream<Path> files = Files.list(directory)) {
            assertEquals(Set.of(file()), files.collect(Collectors.toSet()));
        }
    }

    private static Stream<Arguments> invalidDocuments() {
        return Stream.of(
                Arguments.of("malformed syntax", "{\"schemaVersion\":1,\"foods\":[}"),
                Arguments.of("trailing content", document() + "{}"),
                Arguments.of("empty file", ""),
                Arguments.of("whitespace-only file", " \r\n\t"),
                Arguments.of("null root", "null"),
                Arguments.of("array root", "[]"),
                Arguments.of("missing schema version", "{\"foods\":[]}"),
                Arguments.of("unsupported schema version", "{\"schemaVersion\":2,\"foods\":[]}"),
                Arguments.of("schema version as string", "{\"schemaVersion\":\"1\",\"foods\":[]}"),
                Arguments.of("missing foods array", "{\"schemaVersion\":1}"),
                Arguments.of("foods as object", "{\"schemaVersion\":1,\"foods\":{}}"),
                Arguments.of("null record", document("null")),
                Arguments.of("missing food ID", document(BANANA_RECORD.replace("\"id\":\"food-001\",", ""))),
                Arguments.of("missing food name", document(BANANA_RECORD.replace("\"name\":\"Banana\",", ""))),
                Arguments.of("missing calories", document(BANANA_RECORD.replace("\"calories\":89.0,", ""))),
                Arguments.of("missing protein", document(BANANA_RECORD.replace("\"protein\":1.1,", ""))),
                Arguments.of("missing carbs", document(BANANA_RECORD.replace("\"carbs\":22.8,", ""))),
                Arguments.of("missing fat", document(BANANA_RECORD.replace(",\"fat\":0.3", ""))),
                Arguments.of("blank food ID", document(BANANA_RECORD.replace("food-001", " "))),
                Arguments.of("blank food name", document(BANANA_RECORD.replace("Banana", " "))),
                Arguments.of("duplicate food IDs", document(BANANA_RECORD,
                        RICE_RECORD.replace("food-002", "food-001"))),
                Arguments.of("duplicate normalized names", document(BANANA_RECORD,
                        RICE_RECORD.replace("Rice", "  bANANA  "))),
                Arguments.of("negative calories", document(BANANA_RECORD.replace("89.0", "-1.0"))),
                Arguments.of("negative protein", document(BANANA_RECORD.replace("1.1", "-1.0"))),
                Arguments.of("negative carbs", document(BANANA_RECORD.replace("22.8", "-1.0"))),
                Arguments.of("negative fat", document(BANANA_RECORD.replace("0.3", "-1.0"))),
                Arguments.of("non-finite overflow", document(BANANA_RECORD.replace("89.0", "1e309"))),
                Arguments.of("NaN literal", document(BANANA_RECORD.replace("89.0", "NaN"))),
                Arguments.of("infinity literal", document(BANANA_RECORD.replace("89.0", "Infinity"))),
                Arguments.of("numeric food ID", document(BANANA_RECORD.replace("\"food-001\"", "1"))),
                Arguments.of("boolean food name", document(BANANA_RECORD.replace("\"Banana\"", "true"))),
                Arguments.of("numeric string as nutrient", document(BANANA_RECORD.replace("89.0", "\"89.0\""))),
                Arguments.of("null nutrient", document(BANANA_RECORD.replace("89.0", "null"))));
    }

    private Path file() {
        return directory.resolve("food-bank.json");
    }

    private JsonFoodBankDataAccessObject populatedDao() throws IOException {
        Files.writeString(file(), document(BANANA_RECORD, RICE_RECORD));
        return new JsonFoodBankDataAccessObject(file());
    }

    private JsonObject readDocument() throws IOException {
        return JsonParser.parseString(Files.readString(file())).getAsJsonObject();
    }

    private static String document(String... records) {
        return "{\"schemaVersion\":1,\"foods\":[" + String.join(",", records) + "]}";
    }

    private static FoodItem banana() {
        return new FoodItem("food-001", "Banana", new NutritionTotals(89, 1.1, 22.8, 0.3));
    }

    private static FoodItem rice() {
        return new FoodItem("food-002", "Rice", new NutritionTotals(130, 2.7, 28, 0.4));
    }

    private void assertFileUnchanged(byte[] original) throws IOException {
        assertArrayEquals(original, Files.readAllBytes(file()));
    }

    private void assertOriginalFoods(JsonFoodBankDataAccessObject dao, byte[] original) throws IOException {
        assertEquals(2, dao.getAllFoods().size());
        assertFood(banana(), dao.getFoodById("food-001"));
        assertFood(rice(), dao.getFoodById("food-002"));
        assertFileUnchanged(original);
    }

    private static void assertFood(FoodItem expected, FoodItem actual) {
        NutritionTotals expectedNutrition = expected.getNutritionPer100g();
        NutritionTotals actualNutrition = actual.getNutritionPer100g();
        assertAll(
                () -> assertEquals(expected.getId(), actual.getId()),
                () -> assertEquals(expected.getName(), actual.getName()),
                () -> assertEquals(expectedNutrition.getCalories(), actualNutrition.getCalories()),
                () -> assertEquals(expectedNutrition.getProtein(), actualNutrition.getProtein()),
                () -> assertEquals(expectedNutrition.getCarbs(), actualNutrition.getCarbs()),
                () -> assertEquals(expectedNutrition.getFat(), actualNutrition.getFat()));
    }
}
