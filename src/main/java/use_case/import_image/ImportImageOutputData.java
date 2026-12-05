package use_case.import_image;

import entity.Canvas;

import java.awt.image.BufferedImage;

public class ImportImageOutputData {
    private final String imageId;
    private final BufferedImage image;

    public ImportImageOutputData(String imageId, BufferedImage image) {
        this.imageId = imageId;
        this.image = image;
    }

    public String getImageId() {return this.imageId;}

    public BufferedImage getImage() {return this.image;}

}
