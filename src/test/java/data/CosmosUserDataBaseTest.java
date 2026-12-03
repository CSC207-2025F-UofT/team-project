package data;

import entity.User;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CosmosUserDataBaseTest {
    @Test
    void userSurvivesRoundTrip() {
        User user = User.register("alice");
        user.saveProduct("p1");
        user.addOutfit("Summer");

        User loaded = CosmosUserDataBase.fromDocument(CosmosUserDataBase.toDocument(user));

        assertEquals("alice", loaded.getUsername());
        assertEquals(Set.of("Saved", "Summer"), loaded.getOutfitNames());
        assertEquals(Set.of("p1"), loaded.getSavedItemIDs());
        assertTrue(loaded.getOutfitItemIds("Summer").isEmpty());
    }

    @Test
    void documentIdAvoidsCharactersCosmosRejects() {
        assertTrue(CosmosUserDataBase.documentId("a/b\\c?d#e").matches("[A-Za-z0-9_-]+"));
    }
}
