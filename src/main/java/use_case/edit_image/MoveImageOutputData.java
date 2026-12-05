package use_case.edit_image;

public class MoveImageOutputData {

    private final String imageId;
    private final int x;
    private final int y;
    private final boolean visible;

    public MoveImageOutputData(String imageId, int x, int y, boolean visible) {
        this.imageId = imageId;
        this.x = x;
        this.y = y;
        this.visible = visible;
    }

    public String getImageId() {return this.imageId;}

    public int getX() {return this.x;}

    public int getY() {return this.y;}

    public boolean getVisible() {return this.visible;}

}
