package UseCases.EditUserProfile;

import BoundaryData.InputData;

public class EditUserProfileInputData extends InputData{
    private String firstName;
    private String lastName;
    private Integer age;
    private String gender;
    private String occupation;
    private String biography;
    private String contactUrl;
    private String profilePictureUrl;

    public EditUserProfileInputData(String firstName, String lastName, int age, String gender, String occupation, 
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

    public int getAge() {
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
