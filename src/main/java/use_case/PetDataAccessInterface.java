package use_case;

import java.util.List;

import entity.Pet;
import use_case.add_pet.AddPetDataAccessInterface;
import use_case.remove_pet.RemovePetDataAccessInterface;
import use_case.filter_pets.FilterPetsDataAccessInterface;
import use_case.view_pet_details.ViewPetDetailsDataAccessInterface;

/**
 * Everything the app needs from pet storage.
 *
 * <p>Interface Segregation: AddPetInteractor still depends only on AddPetDataAccessInterface,
 * RemovePetInteractor only on RemovePetDataAccessInterface, and FilterPetsInteractor only on
 * FilterPetsDataAccessInterface. This interface groups them,
 * plus the read methods the pet gallery needs, so Main can depend on ONE abstraction and swap
 * AWS for CSV without touching any use case (Dependency Inversion + Open/Closed).</p>
 *
 * <p>Implemented by ApiPetDataAccessObject (AWS) and FilePetDataAccessObject (CSV).</p>
 */
public interface PetDataAccessInterface extends
        AddPetDataAccessInterface,
        RemovePetDataAccessInterface,
        FilterPetsDataAccessInterface,
        ViewPetDetailsDataAccessInterface {

    /** Returns the pet with this id, or null if there is no such pet. */
    Pet get(String petId);

    /** Returns all pets. */
    List<Pet> getAll();
}
