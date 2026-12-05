package use_case.edit_image;

import java.awt.image.BufferedImage;

public class ScaleImageOutputData {
    private final String imageId;
    private final BufferedImage image;
    private final boolean visible;

    public ScaleImageOutputData(String imageId, BufferedImage image, boolean visible) {
        this.imageId = imageId;
        this.image = image;
        this.visible = visible;
    }

    public String getImageId() {return this.imageId;}

    public BufferedImage getImage() {return this.image;}

    public boolean getVisible() {return this.visible;}

}
