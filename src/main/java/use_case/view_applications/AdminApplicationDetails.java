package use_case.view_applications;

import entity.ApplicationStatus;
import java.time.LocalDate;

public class AdminApplicationDetails {
    private final String applicationID;
    private final String petID;
    private final String adopterUsername;
    private final String firstName;
    private final String lastName;
    private final String address;
    private final String email;
    private final String phone;
    private final String reason;
    private final LocalDate date;
    private final ApplicationStatus status;

    public AdminApplicationDetails(
            String applicationID,
            String petID,
            String adopterUsername,
            String firstName,
            String lastName,
            String address,
            String email,
            String phone,
            String reason,
            LocalDate date,
            ApplicationStatus status) {
        this.applicationID = applicationID;
        this.petID = petID;
        this.adopterUsername = adopterUsername;
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.email = email;
        this.phone = phone;
        this.reason = reason;
        this.date = date;
        this.status = status;
    }

    public String getApplicationID() {
        return applicationID;
    }

    public String getPetID() {
        return petID;
    }

    public String getAdopterUsername() {
        return adopterUsername;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getAddress() {
        return address;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getReason() {
        return reason;
    }

    public LocalDate getDate() {
        return date;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

}
