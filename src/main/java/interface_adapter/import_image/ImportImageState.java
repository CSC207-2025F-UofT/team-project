package interface_adapter.import_image;

import interface_adapter.canvas.CanvasState;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class ImportImageState {

    private List<DrawnImage> images = new ArrayList<>();
    private String errorMessage;

    public List<DrawnImage> getImages() {
        return images;
    }

    public void setImages(List<DrawnImage> images) {
        this.images = images;
    }

    public String getErrorMessage() {return this.errorMessage;}

    public void setErrorMessage(String message) {this.errorMessage = message;}

    public void addDrawnImage(String imageId, BufferedImage image, int x, int y, boolean visible) {
        images.add(new DrawnImage(imageId, image, x, y, visible));
    }
    public void moveDrawnImage(String imageId, int x, int y) {
        for (DrawnImage image : images) {
            if (image.getImageId().equals(imageId)) {
                image.setPosition(x, y);
            }
        }
    }

    public void scaleDrawnImage(String imageId, BufferedImage scaledImage) {
        for (DrawnImage image : images) {
            if (image.getImageId().equals(imageId)) {
                image.setScaledImage(scaledImage);
            }
        }
    }

    /**
     * The display data for one image layer
     */
    public static class DrawnImage {
        private final String imageId;
        private BufferedImage image;
        private int x;
        private int y;
        private boolean visible;

        public DrawnImage(String imageId, BufferedImage image, int x, int y, boolean visible) {
            this.imageId = imageId;
            this.image = image;
            this.x = x;
            this.y = y;
            this.visible = visible;
        }

        public String getImageId() {
            return this.imageId;
        }

        public BufferedImage getImage() {
            return image;
        }

        public void setScaledImage(BufferedImage scaledImage) {
            this.image = scaledImage;
        }

        ;

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        public boolean isVisible() {
            return visible;
        }

        public void setPosition(int x, int y) {
            this.x = x;
            this.y = y;
        }

    }
}
