package data_access;

import java.util.Optional;
import java.util.function.Function;

import entity.Pet;
import entity.PetStatus;
import use_case.review_applications.ReviewApplicationsPetDataAccessInterface;
import use_case.submit_application.SubmitApplicationPetDataAccessInterface;
import use_case.track_applications.TrackApplicationsPetDataAccessInterface;

/**
 * Lets the application screens treat a rescue's cat like a shelter cat: they look in the shelter's file first and
 * then in the rescue feed.
 */
public class ApplicationPetDirectory implements SubmitApplicationPetDataAccessInterface,
        TrackApplicationsPetDataAccessInterface, ReviewApplicationsPetDataAccessInterface {
    private static final String RESCUE_ID_PREFIX = "rescuegroups:";

    private final FilePetDataAccessObject shelter;
    private final Function<String, Optional<Pet>> anyCat;

    /**
     * Creates the directory.
     *
     * @param shelter the shelter's own pets
     * @param anyCat finds a cat by id in the shelter or the rescue feed
     */
    public ApplicationPetDirectory(FilePetDataAccessObject shelter, Function<String, Optional<Pet>> anyCat) {
        this.shelter = shelter;
        this.anyCat = anyCat;
    }

    @Override
    public boolean isAvailable(String petId) {
        if (shelter.findById(petId) != null) {
            return shelter.isAvailable(petId);
        }
        return anyCat.apply(petId).map(pet -> pet.getStatus() == PetStatus.AVAILABLE).orElse(false);
    }

    @Override
    public String getPetName(String petId) {
        if (shelter.findById(petId) != null) {
            return shelter.getPetName(petId);
        }
        final Optional<Pet> found = anyCat.apply(petId);
        if (found.isPresent()) {
            return found.get().getName();
        }
        if (petId.startsWith(RESCUE_ID_PREFIX)) {
            return "Rescue cat no longer listed";
        }
        return shelter.getPetName(petId);
    }
}
