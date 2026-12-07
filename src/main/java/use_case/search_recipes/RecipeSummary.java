package use_case.search_recipes;

/** A short summary of a recipe returned by a recipe search. */
public class RecipeSummary {
  private final String apiId;
  private final String name;
  private final String category; // may be "" when it came from filter.php
  private final String imageUrl;

  /**
   * Creates a recipe summary.
   *
   * @param apiId the recipe's id in the recipe API
   * @param name the recipe name
   * @param category the recipe category, or "" if unknown
   * @param imageUrl the URL of the recipe's thumbnail image
   */
  public RecipeSummary(String apiId, String name, String category, String imageUrl) {
    this.apiId = apiId;
    this.name = name;
    this.category = category;
    this.imageUrl = imageUrl;
  }

  public String getApiId() {
    return apiId;
  }

  public String getName() {
    return name;
  }

  public String getCategory() {
    return category;
  }

  public String getImageUrl() {
    return imageUrl;
  }
}
