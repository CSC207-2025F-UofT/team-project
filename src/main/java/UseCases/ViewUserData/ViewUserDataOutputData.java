package UseCases.ViewUserData;

import BoundaryData.OutputData;
import java.util.Set;

public class ViewUserDataOutputData extends OutputData{
    // user profile data
    private final String firstName;
    private final String lastName;
    private final Integer age;
    private final String gender;
    private final String occupation;
    private final String biography;
    private final String contactUrl;
    private final String profilePictureUrl;

    // whether current user can edit a profile
    private final boolean editable;

    // user organization data
    private final String organizationName;
    private final Set<String> departmentNames;

    // user questionnaire data
    private final Object workHabit;
    private final Object favDrink;
    private final Object eveningHabit;
    private final Object favConvo;
    private final Object favDestination;
    private final Object sleepHabit;
    private final Object milkCereal;

    public ViewUserDataOutputData(String firstName, String lastName, int age, String gender, String occupation, 
        String biography, String contactUrl, String profilePictureUrl, boolean editable, String organizationName, 
        Set<String> departmentNames, Object workHabit, Object favDrink, Object eveningHabit, Object favConvo, 
        Object favDestination, Object sleepHabit, Object milkCereal) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.gender = gender;
        this.occupation = occupation;
        this.biography = biography;
        this.contactUrl = contactUrl;
        this.profilePictureUrl = profilePictureUrl;

        this.editable = editable;

        this.organizationName = organizationName;
        this.departmentNames = departmentNames;

        this.workHabit = workHabit;
        this.favDrink = favDrink;
        this.eveningHabit = eveningHabit;
        this.favConvo = favConvo;
        this.favDestination = favDestination;
        this.sleepHabit = sleepHabit;
        this.milkCereal = milkCereal;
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

    public boolean getEditable() {
        return editable;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public Set<String> getDepartmentNames() {
        return departmentNames;
    }

    public Object getWorkHabit() {
        return workHabit;
    }

    public Object getFavDrink () {
        return favDrink;
    }

    public Object getEveningHabit () {
        return eveningHabit;
    }

    public Object getFavConvo () {
        return favConvo;
    }

    public Object getFavDestination () {
        return favDestination;
    }

    public Object getSleepHabit () {
        return sleepHabit;
    }

    public Object getMilkCereal () {
        return milkCereal;
    }
}
