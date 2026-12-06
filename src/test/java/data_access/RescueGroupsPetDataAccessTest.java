package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import entity.ExternalPetListing;
import entity.Pet;
import entity.PetAgeGroup;
import entity.PetProfileDetails;
import entity.PetSex;
import entity.PetStatus;
import entity.Species;
import entity.Temperament;

class RescueGroupsPetDataAccessTest {
    private static final Instant MONDAY = Instant.parse("2026-12-07T15:00:00Z");

    @TempDir
    Path folder;

    private static Pet cat(String id, String about) {
        return new Pet("rescuegroups:" + id, "Mochi", Species.CAT, "Tabby", 2, PetSex.FEMALE,
                List.of(Temperament.PLAYFUL, Temperament.GOOD_WITH_KIDS), "Needs a special diet", false, true, false,
                null, "https://cdn.example.test/mochi.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Brown", "Short", null),
                new ExternalPetListing("Sample Rescue", "https://rescue.example.test", about, "2 years old", true,
                        PetAgeGroup.YOUNG, true, null));
    }

    private static Clock at(Instant instant) {
        return Clock.fixed(instant, ZoneOffset.UTC);
    }

    private Path file() {
        return folder.resolve("data").resolve("rescuegroups-listings.json");
    }

    @Test
    void firstRunDownloadsAndSavesTheCatsWithTheirAbout() throws IOException {
        final var listings = new RescueGroupsPetDataAccess("key", file(), at(MONDAY),
                () -> List.of(cat("1", "Mochi is a playful young girl.")));

        listings.refreshIfDue();

        assertEquals("Mochi is a playful young girl.",
                listings.getAvailablePets().get(0).getExternalListing().description());
        final RescueGroupsListingFile.Saved saved = RescueGroupsListingFile.read(file());
        assertEquals(MONDAY, saved.savedAt());
        assertEquals("Mochi is a playful young girl.", saved.pets().get(0).getExternalListing().description());
    }

    @Test
    void aRestartWithinAWeekShowsTheSavedCatsWithoutDownloading() throws IOException {
        new RescueGroupsPetDataAccess("key", file(), at(MONDAY), () -> List.of(cat("1", "Saved about."))).refresh();
        final AtomicInteger downloads = new AtomicInteger();
        final var restarted = new RescueGroupsPetDataAccess("key", file(), at(MONDAY.plus(Duration.ofDays(6))),
                () -> {
                    downloads.incrementAndGet();
                    return List.of();
                });

        restarted.refreshIfDue();

        assertEquals(0, downloads.get());
        assertEquals("Saved about.", restarted.getAvailablePets().get(0).getExternalListing().description());
    }

    @Test
    void aWeekLaterDownloadsAgainAndUpdatesTheSavedCopy() throws IOException {
        new RescueGroupsPetDataAccess("key", file(), at(MONDAY), () -> List.of(cat("1", "Old about."))).refresh();
        final Instant nextMonday = MONDAY.plus(RescueGroupsPetDataAccess.REFRESH_INTERVAL);
        final var later = new RescueGroupsPetDataAccess("key", file(), at(nextMonday),
                () -> List.of(cat("2", "New about.")));

        later.refreshIfDue();

        assertEquals("rescuegroups:2", later.getAvailablePets().get(0).getId());
        final RescueGroupsListingFile.Saved saved = RescueGroupsListingFile.read(file());
        assertEquals(nextMonday, saved.savedAt());
        assertEquals("New about.", saved.pets().get(0).getExternalListing().description());
    }

    @Test
    void withoutAKeyShowsTheSavedCatsAndNeverDownloads() throws IOException {
        final var noKeyYet = new RescueGroupsPetDataAccess(null, file(), at(MONDAY), List::of);
        assertFalse(noKeyYet.hasListings());

        new RescueGroupsPetDataAccess("key", file(), at(MONDAY), () -> List.of(cat("1", "About."))).refresh();
        final var teammate = new RescueGroupsPetDataAccess(" ", file(), at(MONDAY.plus(Duration.ofDays(30))),
                () -> {
                    throw new IOException("No key, so this must not run.");
                });

        assertTrue(teammate.hasListings());
        teammate.refreshIfDue();
        assertEquals(1, teammate.getAvailablePets().size());
        assertTrue(teammate.hasListings());
    }

    @Test
    void anUnreadableSavedCopyIsReplacedByTheNextDownload() throws IOException {
        Files.createDirectories(file().getParent());
        Files.writeString(file(), "not json");
        final var listings = new RescueGroupsPetDataAccess("key", file(), at(MONDAY), () -> List.of(cat("1", "A.")));

        listings.refreshIfDue();

        assertEquals(1, RescueGroupsListingFile.read(file()).pets().size());
    }

    @Test
    void aFailedSaveStillShowsTheDownloadedCats() throws IOException {
        final Path blocked = folder.resolve("not-a-folder");
        Files.writeString(blocked, "");
        final var listings = new RescueGroupsPetDataAccess("key", blocked.resolve("listings.json"), at(MONDAY),
                () -> List.of(cat("1", "A.")));

        listings.refresh();

        assertEquals(1, listings.getAvailablePets().size());
    }

    @Test
    void aFailedDownloadKeepsTheSavedCats() throws IOException {
        new RescueGroupsPetDataAccess("key", file(), at(MONDAY), () -> List.of(cat("1", "A."))).refresh();
        final var listings = new RescueGroupsPetDataAccess("key", file(), at(MONDAY.plus(Duration.ofDays(8))),
                () -> {
                    throw new IOException("RescueGroups is down.");
                });

        assertThrows(IOException.class, listings::refreshIfDue);
        assertEquals(1, listings.getAvailablePets().size());
    }

    @Test
    void withoutAFileKeepsListingsInMemoryOnly() throws IOException {
        final var listings = new RescueGroupsPetDataAccess("key", null, at(MONDAY), () -> List.of(cat("1", "A.")));

        assertFalse(listings.hasListings());
        listings.refreshIfDue();
        listings.refreshIfDue();
        assertTrue(listings.hasListings());
        assertTrue(new RescueGroupsPetDataAccess("key").isConfigured());
    }

    @Test
    void theSavedCopyKeepsEveryFieldTheProfileAndFiltersUse() throws IOException {
        final Pet localCat = new Pet("local-1", "Pip", Species.CAT, "Siamese", 5, PetSex.MALE, List.of(), "",
                true, false, true, new BigDecimal("75.50"), "", PetStatus.ADOPTED,
                new PetProfileDetails("", "", true));
        RescueGroupsListingFile.write(file(), MONDAY, List.of(cat("1", "About."), localCat));

        final List<Pet> read = RescueGroupsListingFile.read(file()).pets();
        final Pet rescue = read.get(0);
        final ExternalPetListing listing = rescue.getExternalListing();

        assertEquals("Mochi", rescue.getName());
        assertEquals(PetSex.FEMALE, rescue.getSex());
        assertEquals(List.of(Temperament.PLAYFUL, Temperament.GOOD_WITH_KIDS), rescue.getTemperamentTags());
        assertEquals("Needs a special diet", rescue.getHealthNotes());
        assertEquals("https://cdn.example.test/mochi.jpg", rescue.getPhotoPath());
        assertEquals("Brown", rescue.getProfileDetails().getColor());
        assertEquals("Short", rescue.getProfileDetails().getHairLength());
        assertNull(rescue.getProfileDetails().getMicrochipped());
        assertNull(rescue.getAdoptionFee());
        assertEquals("Sample Rescue", listing.organization());
        assertEquals("https://rescue.example.test", listing.website());
        assertEquals("2 years old", listing.ageLabel());
        assertTrue(listing.knownAge());
        assertEquals(PetAgeGroup.YOUNG, rescue.getAgeGroup());
        assertTrue(listing.vaccinated());
        assertNull(listing.spayedNeutered());
        final Pet local = read.get(1);
        assertNull(local.getExternalListing());
        assertEquals(new BigDecimal("75.50"), local.getAdoptionFee());
        assertEquals(PetStatus.ADOPTED, local.getStatus());
        assertTrue(local.needsMedication());
        assertTrue(local.getProfileDetails().getMicrochipped());
    }
}
