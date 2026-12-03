package use_case.filter_recipe;

public class FilterRecipeInputData {
    private final String category;
    private final String area;
    private final DietaryPreference dietaryPreference;

    public FilterRecipeInputData(String category, String area, DietaryPreference dietaryPreference){
        this.category = category;
        this.area = area;
        this.dietaryPreference = dietaryPreference;
    }
    public FilterRecipeInputData(
            String category,
            DietaryPreference dietaryPreference) {
        this(category, "", dietaryPreference);
    }

    public String getCategory(){return category;}

    public String getArea(){return area;}

    public DietaryPreference getDietaryPreference(){return dietaryPreference;}
}
