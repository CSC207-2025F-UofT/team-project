// test that calls the AWS to verify that
// ApiPetDataAccessObject.getAllPets() fetches real pet data from the backend.

package data_access;

import entity.Pet;
import frameworks.data_access.ApiClient;
import frameworks.data_access.ApiPetDataAccessObject;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ApiPetDataAccessObjectTest {

    @Test
    void testRealAWSGetAllPets() {
        ApiClient apiClient = new ApiClient("https://b4x2yy34u3.execute-api.us-east-2.amazonaws.com/dev");

        // fetching all pets through the DAO
        ApiPetDataAccessObject dao = new ApiPetDataAccessObject(apiClient);
        List<Pet> pets = dao.getAllPets();

        // checks that the list is not empty
        assertNotNull(pets);
        assertFalse(pets.isEmpty());

        // real test pet ("TEST-PET-001", "Mochi") from AWS response
        Pet pet = pets.stream().filter(p -> "TEST-PET-001".equals(p.getPetId())).findFirst()
                .orElseThrow(() -> new AssertionError("TEST-PET-001 not found in AWS response"));

        assertEquals("Mochi", pet.getName());
        assertEquals("Golden Retriever", pet.getBreed());
        assertEquals("Female", pet.getGender());
        assertEquals(2, pet.getAge());
        // make sure missing fields are given default values without throwing NullPointerException
        assertFalse(pet.isVaccinated());
        assertEquals(0.0, pet.getWeight());
        assertEquals("", pet.getImagePath());
    }
}