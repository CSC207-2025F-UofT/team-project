package use_case.view_pet_details;

import entity.Pet;

public interface ViewPetDetailsDataAccessInterface {
  Pet get(String petId);
}
