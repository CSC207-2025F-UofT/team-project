package interface_adapter.track_applications;

/**
 * One application, formatted as text for the My Applications table.
 */
public final class ApplicationRow {

    private final String applicationId;
    private final String petName;
    private final String submittedAt;
    private final String status;
    private final String adminNote;

    /**
     * Creates a table row.
     * @param applicationId the application's id, used when the adopter withdraws it
     * @param petName the name of the pet applied for
     * @param submittedAt the submission date as text
     * @param status the current status as text
     * @param adminNote the shelter's note, or a placeholder if there is none
     */
    public ApplicationRow(String applicationId, String petName, String submittedAt, String status,
                          String adminNote) {
        this.applicationId = applicationId;
        this.petName = petName;
        this.submittedAt = submittedAt;
        this.status = status;
        this.adminNote = adminNote;
    }

    public String getApplicationId() {
        return applicationId;
    }

    /**
     * Returns a copy of this row with a new status.
     * @param newStatus the new status as text
     * @return the changed row
     */
    public ApplicationRow withStatus(String newStatus) {
        return new ApplicationRow(applicationId, petName, submittedAt, newStatus, adminNote);
    }

    public String getPetName() {
        return petName;
    }

    public String getSubmittedAt() {
        return submittedAt;
    }

    public String getStatus() {
        return status;
    }

    public String getAdminNote() {
        return adminNote;
    }
}
