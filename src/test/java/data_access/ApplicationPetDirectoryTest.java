package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import entity.Pet;
import entity.PetSex;
import entity.PetStatus;
import entity.Species;

class ApplicationPetDirectoryTest {
    @TempDir
    private Path folder;

    private static Pet cat(String id, String name) {
        return new Pet(id, name, Species.CAT, "Tabby", 2, PetSex.FEMALE, List.of(), "", false, true, true,
                BigDecimal.TEN, "", PetStatus.AVAILABLE);
    }

    private ApplicationPetDirectory directory() {
        final FilePetDataAccessObject shelter =
                new FilePetDataAccessObject(folder.resolve("pets.json"), List.of(cat("1", "Miso")));
        final Pet rescue = cat("rescuegroups:9", "Fern");
        return new ApplicationPetDirectory(shelter,
                id -> "rescuegroups:9".equals(id) ? Optional.of(rescue) : Optional.empty());
    }

    @Test
    void findsShelterAndRescueCats() {
        final ApplicationPetDirectory directory = directory();

        assertTrue(directory.isAvailable("1"));
        assertEquals("Miso", directory.getPetName("1"));
        assertTrue(directory.isAvailable("rescuegroups:9"));
        assertEquals("Fern", directory.getPetName("rescuegroups:9"));
    }

    @Test
    void aRescueCatThatLeftTheFeedIsNamedAsSuch() {
        final ApplicationPetDirectory directory = directory();

        assertFalse(directory.isAvailable("rescuegroups:404"));
        assertEquals("Rescue cat no longer listed", directory.getPetName("rescuegroups:404"));
    }

    @Test
    void anUnknownShelterIdIsStillAnError() {
        assertThrows(IllegalArgumentException.class, () -> directory().getPetName("404"));
    }
}
