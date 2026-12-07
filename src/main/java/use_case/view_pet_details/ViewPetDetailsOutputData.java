package use_case.view_pet_details;

import entity.Pet;

public class ViewPetDetailsOutputData {

  private final String petId;
  private final String name;
  private final String breed;
  private final String gender;
  private final boolean vaccinated;
  private final int age;
  private final double weight;
  private final String imagePath;

  public ViewPetDetailsOutputData(Pet pet) {
    this.petId = pet.getPetId();
    this.name = pet.getName();
    this.breed = pet.getBreed();
    this.gender = pet.getGender();
    this.vaccinated = pet.isVaccinated();
    this.age = pet.getAge();
    this.weight = pet.getWeight();
    this.imagePath = pet.getImagePath();
  }

  public String getPetId() {
    return petId;
  }

  public String getName() {
    return name;
  }

  public String getBreed() {
    return breed;
  }

  public String getGender() {
    return gender;
  }

  public boolean isVaccinated() {
    return vaccinated;
  }

  public int getAge() {
    return age;
  }

  public double getWeight() {
    return weight;
  }

  public String getImagePath() {
    return imagePath;
  }
}
