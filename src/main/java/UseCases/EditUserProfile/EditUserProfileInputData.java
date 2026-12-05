package UseCases.EditUserProfile;

import BoundaryData.InputData;

public class EditUserProfileInputData extends InputData{
    private final String firstName;
    private final String lastName;
    private final Integer age;
    private final String gender;
    private final String occupation;
    private final String biography;
    private final String contactUrl;
    private final String profilePictureUrl;

    public EditUserProfileInputData(String firstName, String lastName, Integer age, String gender, String occupation, 
    String biography, String contactUrl, String profilePictureUrl) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.gender = gender;
        this.occupation = occupation;
        this.biography = biography;
        this.contactUrl = contactUrl;
        this.profilePictureUrl = profilePictureUrl;
    }

     public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public Integer getAge() {
        return age;
    }

    public String getGender() {
        return gender;
    }

    public String getOccupation() {
        return occupation;
    }

    public String getBiography() {
        return biography;
    }

    public String getContactUrl() {
        return contactUrl;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }
}
