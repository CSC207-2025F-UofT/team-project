package data_access;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import entity.Pet;
import entity.PetStatus;
import use_case.browse_pets.BrowsePetsDataAccessInterface;
import use_case.check_compatibility.CheckCompatibilityPetDataAccessInterface;
import use_case.manage_pet.ManagePetDataAccessInterface;
import use_case.view_pet_details.ViewPetDetailsDataAccessInterface;

/**
 * Lets the gallery and the detail page read the same pets the admin manages. It only reads; the pet store
 * stays the single place where pets are written.
 */
public class PetCatalog implements BrowsePetsDataAccessInterface, ViewPetDetailsDataAccessInterface,
        CheckCompatibilityPetDataAccessInterface {
    private final ManagePetDataAccessInterface store;
    private final BrowsePetsDataAccessInterface external;

    /**
     * Creates a read-only view over a pet store.
     *
     * @param store the pet store shared with pet management
     */
    public PetCatalog(ManagePetDataAccessInterface store) {
        this(store, List::of);
    }

    /** Combines local shelter listings with a read-only public feed. */
    public PetCatalog(ManagePetDataAccessInterface store, BrowsePetsDataAccessInterface external) {
        this.store = store;
        this.external = external;
    }

    @Override
    public List<Pet> getAvailablePets() {
        return Stream.concat(store.getPets().stream(), external.getAvailablePets().stream())
                .filter(pet -> pet.getStatus() == PetStatus.AVAILABLE)
                .toList();
    }

    @Override
    public Optional<Pet> findById(String petId) {
        return Optional.ofNullable(store.findById(petId))
                .or(() -> external.getAvailablePets().stream().filter(pet -> pet.getId().equals(petId)).findFirst());
    }
}
