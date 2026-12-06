package use_case.edit_image;

import entity.Image;

public class EditImageInputData {
    private final String imageId;
    private final int x;
    private final int y;
    private final int width;
    private final int height;

    public EditImageInputData(String imageId, int x, int y, int width, int height) {
        this.imageId = imageId;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public int getX() { return this.x; }

    public int getY() { return this.y; }

    public int getWidth() {return this.width;}

    public int getHeight() {return this.height;}

    public String getImageId() { return this.imageId; }

}
