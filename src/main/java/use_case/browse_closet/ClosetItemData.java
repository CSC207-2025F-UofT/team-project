package use_case.browse_closet;

public class ClosetItemData {
    private final String name;
    private final String category;
    private final String color;
    private final String imagePath;

    public ClosetItemData(String name, String category, String color, String imagePath) {
        this.name = name;
        this.category = category;
        this.color = color;
        this.imagePath = imagePath;
    }

    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getColor() { return color; }
    public String getImagePath() { return imagePath; }
}