package use_case.import_image;

import entity.Canvas;

import java.awt.image.BufferedImage;
import java.util.List;

public class ImportImageOutputData {
    private final String imageId;
    private final BufferedImage image;
    private final List<String> layerNames;


    public ImportImageOutputData(String imageId, BufferedImage image, List<String> layerNames) {
        this.imageId = imageId;
        this.image = image;
        this.layerNames = layerNames;
    }

    public String getImageId() {return this.imageId;}

    public BufferedImage getImage() {return this.image;}

    public List<String> getLayerNames() {return this.layerNames;}

}
