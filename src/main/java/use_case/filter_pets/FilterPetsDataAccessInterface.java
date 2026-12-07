package use_case.filter_pets;

import entity.Pet;
import java.util.List;

public interface FilterPetsDataAccessInterface {
    List<Pet> getAllPets();
}
