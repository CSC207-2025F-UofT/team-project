package InterfaceAdapter.EditUserProfile;

import InterfaceAdapter.State;

public class EditUserProfileState implements State{
    private String firstName;
    private String lastName;
    private Integer age;
    private String gender;
    private String occupation;
    private String biography;
    private String contactUrl;
    private String profilePictureUrl;
    private String errorMessage;
    private String nextViewName;

    public String getFirstName() {return firstName;}
    public void setFirstName(String firstName) {this.firstName = firstName;}
    public String getLastName() {return lastName;}
    public void setLastName(String lastName) {this.lastName = lastName;}
    public Integer getAge() {return age;}
    public void setAge(Integer age) {this.age = age;}
    public String getGender() {return gender;}
    public void setGender(String gender) {this.gender = gender;}
    public String getOccupation() {return occupation;}
    public void setOccupation(String occupation) {this.occupation = occupation;}
    public String getBiography() {return biography;}
    public void setBiography(String biography) {this.biography = biography;}
    public String getContactUrl() {return contactUrl;}
    public void setContactUrl(String contactUrl) {this.contactUrl = contactUrl;}
    public String getProfilePictureUrl() {return profilePictureUrl;}
    public void setProfilePictureUrl(String profilePictureUrl) {this.profilePictureUrl = profilePictureUrl;}
    public String getErrorMessage() {
        return errorMessage;
    }
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    public String getNextViewName() {
        return nextViewName;
    }
    public void setNextViewName(String nextViewName) {
        this.nextViewName = nextViewName;
    }
}


}
