package use_case.edit_image;

public class MoveImageOutputData {

    private final String imageId;
    private final int x;
    private final int y;

    public MoveImageOutputData(String imageId, int x, int y) {
        this.imageId = imageId;
        this.x = x;
        this.y = y;
    }

    public String getImageId() {return this.imageId;}

    public int getX() {return this.x;}

    public int getY() {return this.y;}

}
