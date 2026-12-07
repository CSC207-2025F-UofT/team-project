package data_access;

import entity.Pet;
import use_case.PetDataAccessInterface;
import use_case.filter_pets.FilterPetsDataAccessInterface;
import use_case.view_pet_details.ViewPetDetailsDataAccessInterface;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InMemoryPetDataAccessObject
        implements PetDataAccessInterface,
        FilterPetsDataAccessInterface,
        ViewPetDetailsDataAccessInterface {

  private final Map<String, Pet> pets =
          new LinkedHashMap<>();

  public InMemoryPetDataAccessObject() {

    save(new Pet(
            "TEST-001",
            "Mochi",
            "Golden Retriever",
            "Female",
            true,
            2,
            25.5,
            ""
    ));

    save(new Pet(
            "TEST-002",
            "Luna",
            "British Shorthair",
            "Female",
            true,
            3,
            4.5,
            ""
    ));

    save(new Pet(
            "TEST-003",
            "Max",
            "German Shepherd",
            "Male",
            false,
            4,
            32.0,
            ""
    ));
  }

  @Override
  public boolean existsById(String petId) {
    return pets.containsKey(petId);
  }

  @Override
  public void save(Pet pet) {
    pets.put(pet.getPetId(), pet);
  }

  @Override
  public Pet get(String petId) {
    System.out.println(
            "[InMemory DAO] Retrieving: " + petId);

    return pets.get(petId);
  }

  @Override
  public List<Pet> getAll() {
    System.out.println(
            "[InMemory DAO] Returning "
                    + pets.size() + " pets");

    return new ArrayList<>(pets.values());
  }

  @Override
  public boolean removeById(String petId) {
    return pets.remove(petId) != null;
  }

  @Override
  public List<Pet> getAllPets() {
    return List.of();
  }
}
