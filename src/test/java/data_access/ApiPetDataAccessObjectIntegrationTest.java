package data_access;

import entity.Pet;
import frameworks.data_access.ApiClient;
import frameworks.data_access.ApiPetDataAccessObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ApiPetDataAccessObjectIntegrationTest {

  private ApiPetDataAccessObject petDao;

  @BeforeEach
  void setUp() {

    ApiClient apiClient = new ApiClient(
            "https://b4x2yy34u3.execute-api.us-east-2.amazonaws.com/dev"
    );

    petDao = new ApiPetDataAccessObject(apiClient);
  }

  @Test
  void testGetAllPets() {

    List<Pet> pets = petDao.getAll();

    assertNotNull(pets);

    assertFalse(
            pets.isEmpty(),
            "AWS returned no pets."
    );

    System.out.println(
            "[API TEST] Total pets: " + pets.size()
    );

    for (Pet pet : pets) {
      System.out.println(
              pet.getPetId() + " | "
                      + pet.getName() + " | "
                      + pet.getBreed()
      );
    }
  }

  @Test
  void testGetIndividualPet() {

    List<Pet> pets = petDao.getAll();

    assertFalse(pets.isEmpty());

    Pet expectedPet = pets.get(0);

    Pet actualPet =
            petDao.get(expectedPet.getPetId());

    assertNotNull(actualPet);

    assertEquals(
            expectedPet.getPetId(),
            actualPet.getPetId()
    );

    assertEquals(
            expectedPet.getName(),
            actualPet.getName()
    );

    assertEquals(
            expectedPet.getBreed(),
            actualPet.getBreed()
    );

    assertEquals(
            expectedPet.getGender(),
            actualPet.getGender()
    );

    assertEquals(
            expectedPet.getAge(),
            actualPet.getAge()
    );

    assertEquals(
            expectedPet.getWeight(),
            actualPet.getWeight(),
            0.001
    );

    assertEquals(
            expectedPet.isVaccinated(),
            actualPet.isVaccinated()
    );

    System.out.println(
            "[API TEST] Retrieved details for: "
                    + actualPet.getName()
    );
  }

  @Test
  void testNonexistentPet() {

    Pet pet = petDao.get(
            "NONEXISTENT-" + java.util.UUID.randomUUID()
    );

    assertNull(pet);
  }
}
