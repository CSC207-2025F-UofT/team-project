package interface_adapter.view_pet_details;

import java.util.List;

/**
 * What the cat detail page shows, already written out as text.
 */
public class PetDetailState {
    private String petId = "";
    private String name = "";
    private String summary = "";
    private String photoPath = "";
    private List<String> basicInfo = List.of();
    private List<String> detailLines = List.of();
    private List<String> healthLines = List.of();
    private String errorMessage = "";
    private String organization = "";
    private String website = "";
    private String description = "";

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the id of the cat on show.
     *
     * @return the cat's id
     */
    public String getPetId() {
        return petId;
    }

    /**
     * Sets the id of the cat on show.
     *
     * @param petId the cat's id
     */
    public void setPetId(String petId) {
        this.petId = petId;
    }

    /**
     * Returns the cat's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the cat's name.
     *
     * @param name the name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the one-line summary, for example "Cat, Tabby, 2 years old".
     *
     * @return the summary
     */
    public String getSummary() {
        return summary;
    }

    /**
     * Sets the one-line summary.
     *
     * @param summary the summary
     */
    public void setSummary(String summary) {
        this.summary = summary;
    }

    /**
     * Returns where the cat's photo is.
     *
     * @return the photo path, empty if there is none
     */
    public String getPhotoPath() {
        return photoPath;
    }

    /**
     * Sets where the cat's photo is.
     *
     * @param photoPath the photo path, empty if there is none
     */
    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    /**
     * Returns the lines of the Basic info section.
     *
     * @return the lines in display order
     */
    public List<String> getBasicInfo() {
        return basicInfo;
    }

    /**
     * Sets the lines of the Basic info section.
     *
     * @param basicInfo the lines in display order
     */
    public void setBasicInfo(List<String> basicInfo) {
        this.basicInfo = List.copyOf(basicInfo);
    }

    /**
     * Returns the lines of the Details section.
     *
     * @return the lines in display order
     */
    public List<String> getDetailLines() {
        return detailLines;
    }

    /**
     * Sets the lines of the Details section.
     *
     * @param detailLines the lines in display order
     */
    public void setDetailLines(List<String> detailLines) {
        this.detailLines = List.copyOf(detailLines);
    }

    /**
     * Returns the lines of the Health section.
     *
     * @return the lines in display order
     */
    public List<String> getHealthLines() {
        return healthLines;
    }

    /**
     * Sets the lines of the Health section.
     *
     * @param healthLines the lines in display order
     */
    public void setHealthLines(List<String> healthLines) {
        this.healthLines = List.copyOf(healthLines);
    }

    /**
     * Returns the error to show, empty when there is none.
     *
     * @return the error message
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error to show.
     *
     * @param errorMessage the message, empty for none
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
