package InterfaceAdapter.ViewUserData;

import InterfaceAdapter.State;

public class ViewUserDataState implements State{
    private String firstName;
    private String lastName;
    private Integer age;
    private String gender;
    private String occupation;
    private String biography;
    private String contactUrl;
    private String profilePictureUrl;
    private boolean editable;
    private String errorMessage;

    public String getFirstName() {return firstName;}
    public void setFirstName(String value) {firstName = value;}
    public String getLastName() {return lastName;}
    public void setLastName(String value) {lastName = value;}
    public Integer getAge() {return age;}
    public void setAge(Integer value) {age = value;}
    public String getGender() {return gender;}
    public void setGender(String value) {gender = value;}
    public String getOccupation() {return occupation;}
    public void setOccupation(String value) {occupation = value;}
    public String getBiography() {return biography;}
    public void setBiography(String value) {biography = value;}
    public String getContactUrl() {return contactUrl;}
    public void setContactUrl(String value) {contactUrl = value;}
    public String getProfilePictureUrl() {return profilePictureUrl;}
    public void setProfilePictureUrl(String value) {profilePictureUrl = value;}
    public boolean isEditable() {return editable;}
    public String getErrorMessage() {return errorMessage;}
    public void setErrorMessage(String value) {errorMessage = value;}
}
