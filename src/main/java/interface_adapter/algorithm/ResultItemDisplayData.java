package interface_adapter.algorithm;

public class ResultItemDisplayData {
    private final String id;
    private final String imagePath;

    public ResultItemDisplayData(String id, String imagePath) {
        this.id = id;
        this.imagePath = imagePath;
    }

    public String getId() { return id; }
    public String getImagePath() { return imagePath; }
}
