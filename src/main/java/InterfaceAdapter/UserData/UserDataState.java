package InterfaceAdapter.UserData;

import InterfaceAdapter.State;

import java.util.HashSet;
import java.util.Set;

public class UserDataState implements State {
    private String firstName;
    private String lastName;
    private Integer age;
    private String gender;
    private String occupation;
    private String biography;
    private String contactUrl;
    private String profilePictureUrl;
    private boolean editable;
    private String organizationName;
    private Set<String> departmentNames = new HashSet<>();
    private Object workHabit;
    private Object favDrink;
    private Object eveningHabit;
    private Object favConvo;
    private Object favDestination;
    private Object sleepHabit;
    private Object milkCereal;
    private String errorMessage;
    private boolean saveSuccessful;

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getOccupation() {
        return occupation;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }

    public String getBiography() {
        return biography;
    }

    public void setBiography(String biography) {
        this.biography = biography;
    }

    public String getContactUrl() {
        return contactUrl;
    }

    public void setContactUrl(String contactUrl) {
        this.contactUrl = contactUrl;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    public boolean isEditable() {
        return editable;
    }

    public void setEditable(boolean editable) {
        this.editable = editable;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public Set<String> getDepartmentNames() {
        return new HashSet<>(departmentNames);
    }

    public void setDepartmentNames(Set<String> departmentNames) {
        this.departmentNames = new HashSet<>(departmentNames);
    }

    public Object getWorkHabit() {
        return workHabit;
    }

    public void setWorkHabit(Object workHabit) {
        this.workHabit = workHabit;
    }

    public Object getFavDrink() {
        return favDrink;
    }

    public void setFavDrink(Object favDrink) {
        this.favDrink = favDrink;
    }

    public Object getEveningHabit() {
        return eveningHabit;
    }

    public void setEveningHabit(Object eveningHabit) {
        this.eveningHabit = eveningHabit;
    }

    public Object getFavConvo() {
        return favConvo;
    }

    public void setFavConvo(Object favConvo) {
        this.favConvo = favConvo;
    }

    public Object getFavDestination() {
        return favDestination;
    }

    public void setFavDestination(Object favDestination) {
        this.favDestination = favDestination;
    }

    public Object getSleepHabit() {
        return sleepHabit;
    }

    public void setSleepHabit(Object sleepHabit) {
        this.sleepHabit = sleepHabit;
    }

    public Object getMilkCereal() {
        return milkCereal;
    }

    public void setMilkCereal(Object milkCereal) {
        this.milkCereal = milkCereal;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public boolean isSaveSuccessful() {
        return saveSuccessful;
    }

    public void setSaveSuccessful(boolean saveSuccessful) {
        this.saveSuccessful = saveSuccessful;
    }
}
