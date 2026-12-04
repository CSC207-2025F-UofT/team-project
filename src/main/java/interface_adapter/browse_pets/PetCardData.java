package interface_adapter.browse_pets;

/**
 * Text for one pet card, already formatted for display.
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
     * @param petId the pet's id, used to open its detail page
     * @param name the pet's name
     * @param summary a short line such as "Cat, Tabby, 2 years old"
     * @param status the adoption status written out in words
     */
    public PetCardData(String petId, String name, String summary, String status) {
        this(petId, name, summary, status, "");
    }

    /**
     * Creates the card with its optional saved photo.
     * @param petId the pet's id
     * @param name the pet's name
     * @param summary the short description
     * @param status the adoption status
     * @param photoPath the saved photo path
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

    public String getPhotoPath() {
        return photoPath;
    }

    public String getOrganization() {
        return organization;
    }

    public String getWebsite() {
        return website;
    }

    /**
     * Returns the pet's id.
     *
     * @return the id
     */
    public String getPetId() {
        return petId;
    }

    /**
     * Returns the pet's name.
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
     * Returns the status in words.
     *
     * @return the status text
     */
    public String getStatus() {
        return status;
    }
}
