package entity;

public class RecommendedActivity {

    private final String placeId;
    private final String name;
    private final String address;
    private final String category;
    private final String description;
    private final double rating;
    private final int reviewCount;
    private final String photoName;
    private final String photoAuthor;
    private final String photoAuthorUri;

    public RecommendedActivity(
            String placeId,
            String name,
            String address,
            String category,
            String description,
            double rating,
            int reviewCount,
            String photoName) {

        this(placeId, name, address, category, description,
                rating, reviewCount, photoName, "", "");
    }

    public RecommendedActivity(
            String placeId,
            String name,
            String address,
            String category,
            String description,
            double rating,
            int reviewCount,
            String photoName,
            String photoAuthor,
            String photoAuthorUri) {

        if (placeId == null || placeId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Place ID cannot be empty.");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Activity name cannot be empty.");
        }

        this.placeId = placeId.trim();
        this.name = name.trim();
        this.address = address == null ? "" : address;
        this.category = category == null
                ? "Sightseeing" : category;
        this.description = description == null
                ? "" : description;
        this.rating = Math.max(0, Math.min(5, rating));
        this.reviewCount = Math.max(0, reviewCount);
        this.photoName = photoName == null ? "" : photoName;
        this.photoAuthor =
                photoAuthor == null ? "" : photoAuthor;
        this.photoAuthorUri =
                photoAuthorUri == null ? "" : photoAuthorUri;
    }

    public String getPlaceId() { return placeId; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public double getRating() { return rating; }
    public int getReviewCount() { return reviewCount; }
    public String getPhotoName() { return photoName; }
    public String getPhotoAuthor() { return photoAuthor; }
    public String getPhotoAuthorUri() { return photoAuthorUri; }

    public boolean hasPhoto() {
        return !photoName.isEmpty();
    }

    public int getRecommendationScore() {
        if (rating <= 0 || reviewCount == 0) {
            return 0;
        }

        double ratingScore = rating / 5.0 * 80.0;
        double popularityScore =
                Math.min(20.0,
                        Math.log1p(reviewCount)
                                / Math.log1p(10000.0) * 20.0);

        return (int) Math.round(
                ratingScore + popularityScore);
    }
}
