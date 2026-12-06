package data_access;

import entity.ClothingItem;
import entity.ClothingType;
import entity.Outfit;
import entity.Tag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqliteRepositoryTest {
    private static final String MODEL = FakeClothingEmbedder.MODEL_ID;

    @TempDir Path folder;
    private Path dbFile;
    private SqliteRepository repository;

    @BeforeEach
    void setUp() {
        dbFile = folder.resolve("test.db");
        repository = new SqliteRepository(new SqliteDatabase(dbFile, MODEL));
    }

    private static ClothingItem item(String id, ClothingType type) {
        return new ClothingItem(id, "Item " + id, type, "/images/" + id + ".png",
                List.of("white", "cotton"), FakeClothingEmbedder.forSeed(id));
    }

    @Test
    void clothingSurvivesReopeningTheDatabase() {
        ClothingItem shirt = item("shirt", ClothingType.TOP);
        repository.saveClothing(shirt);

        SqliteRepository reopened = new SqliteRepository(new SqliteDatabase(dbFile, MODEL));
        ClothingItem loaded = reopened.getClothing().get(0);

        assertEquals("shirt", loaded.getId());
        assertEquals("Item shirt", loaded.getName());
        assertEquals(ClothingType.TOP, loaded.getType());
        assertEquals("/images/shirt.png", loaded.getImagePath());
        assertEquals(List.of("white", "cotton"), loaded.getExtractedFeatures());
        assertEquals(1.0, loaded.getEmbedding().cosineSimilarity(shirt.getEmbedding()), 1e-6);
    }

    @Test
    void clothingKeepsInsertionOrder() {
        repository.saveClothing(item("b", ClothingType.TOP));
        repository.saveClothing(item("a", ClothingType.HAT));
        repository.saveClothing(item("c", ClothingType.SHOES));

        assertEquals(List.of("b", "a", "c"),
                repository.getClothing().stream().map(ClothingItem::getId).collect(Collectors.toList()));
    }

    @Test
    void updateReplacesFieldsButKeepsPosition() {
        repository.saveClothing(item("a", ClothingType.TOP));
        repository.saveClothing(item("b", ClothingType.TOP));
        repository.updateClothing(new ClothingItem("a", "Renamed", ClothingType.HAT,
                "/images/new.png", List.of(), FakeClothingEmbedder.forSeed("new")));

        ClothingItem first = repository.getClothing().get(0);
        assertEquals("Renamed", first.getName());
        assertEquals(ClothingType.HAT, first.getType());
        assertEquals(List.of(), first.getExtractedFeatures());
        assertEquals(FakeClothingEmbedder.forSeed("new"), first.getEmbedding());
    }

    @Test
    void outfitRoundTripKeepsClothingAndTagOrder() {
        repository.saveClothing(item("hat", ClothingType.HAT));
        repository.saveClothing(item("top", ClothingType.TOP));
        repository.saveTag(new Tag("t1", "Summer"));
        repository.saveTag(new Tag("t2", "School"));
        repository.saveOutfit(new Outfit("o1", "Fit", List.of("top", "hat"), List.of("t2", "t1")));

        Outfit loaded = repository.getOutfits().get(0);
        assertEquals("Fit", loaded.getName());
        assertEquals(List.of("top", "hat"), loaded.getClothingIds());
        assertEquals(List.of("t2", "t1"), loaded.getTagIds());
    }

    @Test
    void savingAnExistingOutfitReplacesIt() {
        repository.saveClothing(item("a", ClothingType.TOP));
        repository.saveClothing(item("b", ClothingType.BOTTOM));
        repository.saveOutfit(new Outfit("o1", "Old", List.of("a"), List.of()));
        repository.saveOutfit(new Outfit("o1", "New", List.of("b"), List.of()));

        List<Outfit> outfits = repository.getOutfits();
        assertEquals(1, outfits.size());
        assertEquals("New", outfits.get(0).getName());
        assertEquals(List.of("b"), outfits.get(0).getClothingIds());
    }

    @Test
    void deletingClothingRemovesItFromOutfitsAndDeletesEmptyOutfits() {
        repository.saveClothing(item("a", ClothingType.TOP));
        repository.saveClothing(item("b", ClothingType.BOTTOM));
        repository.saveOutfit(new Outfit("both", "Both", List.of("a", "b"), List.of()));
        repository.saveOutfit(new Outfit("onlyA", "Only A", List.of("a"), List.of()));

        repository.deleteClothing("a");

        List<Outfit> outfits = repository.getOutfits();
        assertEquals(1, outfits.size());
        assertEquals("both", outfits.get(0).getId());
        assertEquals(List.of("b"), outfits.get(0).getClothingIds());
    }

    @Test
    void deleteOutfitKeepsTheClothing() {
        repository.saveClothing(item("a", ClothingType.TOP));
        repository.saveOutfit(new Outfit("o1", "Fit", List.of("a"), List.of()));

        repository.deleteOutfit("o1");

        assertTrue(repository.getOutfits().isEmpty());
        assertEquals(1, repository.getClothing().size());
    }

    @Test
    void failedWriteChangesNothing() {
        repository.saveClothing(item("a", ClothingType.TOP));
        repository.saveOutfit(new Outfit("o1", "Fit", List.of("a"), List.of()));

        // "ghost" does not exist, so the foreign key fails halfway through the save.
        assertThrows(IllegalStateException.class, () -> repository.saveOutfit(
                new Outfit("o1", "Broken", List.of("a", "ghost"), List.of())));

        Outfit unchanged = repository.getOutfits().get(0);
        assertEquals("Fit", unchanged.getName());
        assertEquals(List.of("a"), unchanged.getClothingIds());
    }

    @Test
    void deletingMissingClothingChangesNothing() {
        repository.saveClothing(item("a", ClothingType.TOP));
        repository.saveOutfit(new Outfit("o1", "Fit", List.of("a"), List.of()));

        assertThrows(IllegalArgumentException.class, () -> repository.deleteClothing("missing"));

        assertEquals(1, repository.getClothing().size());
        assertEquals(1, repository.getOutfits().size());
    }

    @Test
    void legacyDatabaseWithoutEmbeddingsIsImported() throws Exception {
        Path legacy = folder.resolve("legacy.db");
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + legacy.toAbsolutePath());
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE clothing_item ("
                    + "id TEXT PRIMARY KEY, name TEXT NOT NULL, type TEXT NOT NULL, image_path TEXT NOT NULL)");
            statement.execute("CREATE TABLE clothing_feature ("
                    + "clothing_id TEXT NOT NULL, position INTEGER NOT NULL, feature TEXT NOT NULL, "
                    + "PRIMARY KEY (clothing_id, position))");
            statement.execute("CREATE TABLE tag (id TEXT PRIMARY KEY, name TEXT NOT NULL)");
            statement.execute("CREATE TABLE outfit (id TEXT PRIMARY KEY, name TEXT NOT NULL)");
            statement.execute("CREATE TABLE outfit_clothing ("
                    + "outfit_id TEXT, clothing_id TEXT, position INTEGER)");
            statement.execute("CREATE TABLE outfit_tag (outfit_id TEXT, tag_id TEXT, position INTEGER)");
            statement.execute("INSERT INTO clothing_item VALUES ('c1', 'Shirt', 'TOP', 'missing.png')");
            statement.execute("INSERT INTO clothing_feature VALUES ('c1', 0, 'cotton')");
            statement.execute("INSERT INTO tag VALUES ('t1', 'Summer')");
            statement.execute("INSERT INTO outfit VALUES ('o1', 'Day')");
            statement.execute("INSERT INTO outfit_clothing VALUES ('o1', 'c1', 0)");
            statement.execute("INSERT INTO outfit_tag VALUES ('o1', 't1', 0)");
        }

        LegacyWardrobeMigration.apply(legacy, new FakeClothingEmbedder(), MODEL);

        SqliteRepository loaded = new SqliteRepository(new SqliteDatabase(legacy, MODEL));
        ClothingItem shirt = loaded.getClothing().get(0);
        assertEquals("Shirt", shirt.getName());
        assertEquals(List.of("cotton"), shirt.getExtractedFeatures());
        assertNotNull(shirt.getEmbedding());
        Outfit outfit = loaded.getOutfits().get(0);
        assertEquals("Day", outfit.getName());
        assertEquals(List.of("c1"), outfit.getClothingIds());
        assertEquals(List.of("t1"), outfit.getTagIds());
    }

    @Test
    void openingWithAnotherEmbeddingModelFails() {
        assertThrows(IllegalStateException.class,
                () -> new SqliteDatabase(dbFile, "fashion-clip-int8"));
    }
}
