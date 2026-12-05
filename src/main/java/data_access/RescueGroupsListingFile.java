package data_access;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import entity.ExternalPetListing;
import entity.Pet;
import entity.PetAgeGroup;
import entity.PetProfileDetails;
import entity.PetSex;
import entity.PetStatus;
import entity.Species;
import entity.Temperament;

/** Saves the rescue cats, with their edited About text, so PawPortal can show them after a restart. */
final class RescueGroupsListingFile {
    private static final String SAVED_AT = "savedAt";
    private static final String CATS = "cats";
    private static final String LISTING = "listing";

    private RescueGroupsListingFile() {
    }

    /** The listings in the file and when they were downloaded. */
    record Saved(Instant savedAt, List<Pet> pets) {
    }

    static void write(Path file, Instant savedAt, List<Pet> pets) throws IOException {
        final JSONArray cats = new JSONArray();
        for (Pet pet : pets) {
            cats.put(writePet(pet));
        }
        final String text = new JSONObject().put(SAVED_AT, savedAt.toString()).put(CATS, cats).toString(2);
        final Path target = file.toAbsolutePath();
        Files.createDirectories(target.getParent());
        // Replace the file only after the complete new copy has been written.
        final Path temporary = Files.createTempFile(target.getParent(), "rescuegroups-", ".tmp");
        try {
            Files.writeString(temporary, text);
            Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    static Saved read(Path file) throws IOException {
        try {
            final JSONObject json = new JSONObject(Files.readString(file));
            final JSONArray cats = json.getJSONArray(CATS);
            final List<Pet> pets = new ArrayList<>();
            for (int i = 0; i < cats.length(); i++) {
                pets.add(readPet(cats.getJSONObject(i)));
            }
            return new Saved(Instant.parse(json.getString(SAVED_AT)), List.copyOf(pets));
        } catch (JSONException | DateTimeParseException | IllegalArgumentException exception) {
            throw new IOException("The saved RescueGroups listings could not be read.", exception);
        }
    }

    private static JSONObject writePet(Pet pet) {
        final JSONArray temperament = new JSONArray();
        pet.getTemperamentTags().forEach(tag -> temperament.put(tag.name()));
        final PetProfileDetails details = pet.getProfileDetails();
        final JSONObject json = new JSONObject()
                .put("id", pet.getId())
                .put("name", pet.getName())
                .put("species", pet.getSpecies().name())
                .put("breed", pet.getBreed())
                .put("ageYears", pet.getAgeYears())
                .put("sex", pet.getSex().name())
                .put("temperamentTags", temperament)
                .put("healthNotes", pet.getHealthNotes())
                .put("needsMedication", pet.needsMedication())
                .put("vaccinated", pet.isVaccinated())
                .put("spayedNeutered", pet.isSpayedNeutered())
                .put("adoptionFee", orNull(pet.getAdoptionFee() == null ? null : pet.getAdoptionFee().toPlainString()))
                .put("photoPath", pet.getPhotoPath())
                .put("status", pet.getStatus().name())
                .put("color", details.getColor())
                .put("hairLength", details.getHairLength())
                .put("microchipped", orNull(details.getMicrochipped()));
        final ExternalPetListing listing = pet.getExternalListing();
        if (listing != null) {
            json.put(LISTING, new JSONObject()
                    .put("organization", listing.organization())
                    .put("website", listing.website())
                    .put("description", listing.description())
                    .put("ageLabel", listing.ageLabel())
                    .put("knownAge", listing.knownAge())
                    .put("ageGroup", listing.ageGroup().name())
                    .put("vaccinated", orNull(listing.vaccinated()))
                    .put("spayedNeutered", orNull(listing.spayedNeutered())));
        }
        return json;
    }

    private static Pet readPet(JSONObject json) {
        final List<Temperament> temperament = new ArrayList<>();
        for (Object tag : json.getJSONArray("temperamentTags")) {
            temperament.add(Temperament.valueOf(String.valueOf(tag)));
        }
        final PetProfileDetails details = new PetProfileDetails(json.getString("color"),
                json.getString("hairLength"), flag(json, "microchipped"));
        final JSONObject saved = json.optJSONObject(LISTING);
        final ExternalPetListing listing = saved == null ? null : new ExternalPetListing(
                saved.getString("organization"), saved.getString("website"), saved.getString("description"),
                saved.getString("ageLabel"), saved.getBoolean("knownAge"),
                PetAgeGroup.valueOf(saved.getString("ageGroup")), flag(saved, "vaccinated"),
                flag(saved, "spayedNeutered"));
        return new Pet(json.getString("id"), json.getString("name"), Species.valueOf(json.getString("species")),
                json.getString("breed"), json.getInt("ageYears"), PetSex.valueOf(json.getString("sex")), temperament,
                json.getString("healthNotes"), json.getBoolean("needsMedication"), json.getBoolean("vaccinated"),
                json.getBoolean("spayedNeutered"),
                json.isNull("adoptionFee") ? null : new BigDecimal(json.getString("adoptionFee")),
                json.getString("photoPath"), PetStatus.valueOf(json.getString("status")), details, listing);
    }

    private static Object orNull(Object value) {
        return value == null ? JSONObject.NULL : value;
    }

    private static Boolean flag(JSONObject json, String key) {
        return json.isNull(key) ? null : json.getBoolean(key);
    }
}
