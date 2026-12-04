package interface_adapter.browse_pets;

/**
 * The text shown on one cat card in the gallery, already formatted for display.
 */
public class PetCardData {
    private final String petId;
    private final String name;
    private final String summary;
    private final String status;
    private final String photoPath;
    private final String organization;
    private final String website;

    /**
     * Creates the card text.
     *
     * @param petId the cat's id, used to open its detail page
     * @param name the cat's name
     * @param summary a short line such as "Cat, Tabby, 2 years old, Female"
     * @param status the adoption status written out in words
     * @param photoPath where the cat's photo is, empty if there is none
     */
    public PetCardData(String petId, String name, String summary, String status, String photoPath) {
        this(petId, name, summary, status, photoPath, "", "");
    }

    /** Creates a card with a photo and source rescue credit. */
    public PetCardData(String petId, String name, String summary, String status, String photoPath,
                       String organization, String website) {
        this.petId = petId;
        this.name = name;
        this.summary = summary;
        this.status = status;
        this.photoPath = photoPath;
        this.organization = organization;
        this.website = website;
    }

    public String getOrganization() {
        return organization;
    }

    public String getWebsite() {
        return website;
    }

    /**
     * Returns the cat's id.
     *
     * @return the id
     */
    public String getPetId() {
        return petId;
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
     * Returns the short description line.
     *
     * @return the summary
     */
    public String getSummary() {
        return summary;
    }

    /**
     * Returns the adoption status in words.
     *
     * @return the status text
     */
    public String getStatus() {
        return status;
    }

    /**
     * Returns where the photo is.
     *
     * @return the photo path, empty if there is none
     */
    public String getPhotoPath() {
        return photoPath;
    }
}
