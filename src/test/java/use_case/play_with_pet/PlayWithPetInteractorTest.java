package use_case.play_with_pet;

import entity.Pet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class PlayWithPetInteractorTest {
    private FakePets pets;
    private Output output;
    private PlayWithPetInteractor interactor;
    @BeforeEach void setUp() {
        pets = new FakePets();
        output = new Output();
        interactor = new PlayWithPetInteractor(pets, output);
    }

    @Test void playingAddsTwoHappinessAndSavesBeforePresenting() {
        pets.stored = pet(5);
        play("alice");
        assertEquals(1, pets.saves);
        assertEquals(7, pets.stored.getHappiness());
        assertEquals(7, output.success.getHappiness());
        assertEquals(4, output.success.getHunger());
        assertEquals(8, output.success.getHealth());
        assertNull(output.error);
    }

    @Test void playingCapsHappinessAtTen() {
        pets.stored = pet(9);
        play("alice");
        assertEquals(10, pets.stored.getHappiness());
        assertEquals(10, output.success.getHappiness());
    }

    @Test void requiresLoginBeforeAccessingStorage() {
        play(" ");
        assertEquals(0, pets.reads);
        assertFailure("Please log in first.");
    }

    @Test void requiresAnAdoptedPet() {
        play("alice");
        assertFailure("Please adopt a pet first.");
        assertEquals(0, pets.saves);
    }

    @Test void reportsReadFailure() {
        pets.readFailure = new IllegalStateException("cannot load");
        play("alice");
        assertFailure("Could not update your pet's progress. Please try again.");
        assertEquals(0, pets.saves);
    }

    @Test void failedSaveDoesNotPresentSuccessOrChangeStoredPet() {
        pets.stored = pet(5);
        pets.saveFailure = new UncheckedIOException(new IOException("disk full"));
        play("alice");
        assertFailure("Could not save your pet's progress. Please try again.");
        assertEquals(5, pets.stored.getHappiness());
    }

    private static Pet pet(int happiness) {
        return new Pet("alice", "Miso", Pet.Species.CAT, "cat.png", 4, happiness, 8,
                Instant.parse("2026-11-30T12:00:00Z"));
    }
    private void play(String username) { interactor.execute(new PlayWithPetInputData(username)); }
    private void assertFailure(String message) {
        assertEquals(message, output.error);
        assertNull(output.success);
    }
    private static class FakePets implements PlayWithPetDataAccessInterface {
        Pet stored;
        int reads;
        int saves;
        RuntimeException readFailure;
        RuntimeException saveFailure;
        @Override public Pet findByOwnerUsername(String username) {
            reads++;
            assertEquals("alice", username);
            if (readFailure != null) throw readFailure;
            // Return a detached copy, matching the file DAO's transaction boundary.
            return stored == null ? null : new Pet(stored.getOwnerUsername(), stored.getName(),
                    stored.getSpecies(), stored.getImageUrl(), stored.getHunger(),
                    stored.getHappiness(), stored.getHealth(), stored.getLastUpdated());
        }
        @Override public void save(Pet pet) {
            saves++;
            if (saveFailure != null) throw saveFailure;
            stored = pet;
        }
    }
    private static class Output implements PlayWithPetOutputBoundary {
        PlayWithPetOutputData success;
        String error;
        @Override public void prepareSuccessView(PlayWithPetOutputData data) { success = data; }
        @Override public void prepareFailView(String message) { error = message; }
    }
}
