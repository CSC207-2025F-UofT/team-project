package data.user;

import entity.User;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CosmosUserDataBaseTest {
    @Test
    void userSurvivesRoundTrip() {
        User user = User.register("alice", "secret");
        user.saveProduct("p1");
        user.addOutfit("Summer");

        User loaded = CosmosUserDataBase.fromDocument(CosmosUserDataBase.toDocument(user));

        assertEquals("alice", loaded.getUsername());
        assertEquals("secret", loaded.getPassword());
        assertEquals(Set.of("Saved", "Summer"), loaded.getOutfitNames());
        assertEquals(Set.of("p1"), loaded.getSavedItemIDs());
        assertTrue(loaded.getOutfitItemIds("Summer").isEmpty());
    }

    @Test
    void documentStoresPassword() {
        assertEquals("secret", CosmosUserDataBase.toDocument(User.register("alice", "secret"))
                .path("password").asText());
    }

    @Test
    void documentIdIsTheUsername() {
        assertEquals("alice", CosmosUserDataBase.toDocument(User.register("alice", "secret"))
                .path("id").asText());
    }
}
