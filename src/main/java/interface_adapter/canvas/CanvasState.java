package interface_adapter.canvas;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import entity.Canvas;

/**
 * The state for the Canvas View Model.
 * Holds only plain display data (no entities), so the View never depends on entity classes.
 */
public class CanvasState {

    private String projectId;
    private String projectTitle;
    private String publishName;
    private String publishMessage = "";
    private String saveMessage = "";
    private Canvas canvas;
    private int canvasWidth;
    private int canvasHeight;
    private Color canvasColour;
    private String errorMessage;
    private String userId;
    private String displayName;
    private boolean canUndo;
    private boolean canRedo;

    private List<String> layerNames = new ArrayList<>();
    private String selectedLayerName;

    private List<DrawnImage> images = new ArrayList<>();

    public String getProjectId() {
        return projectId;
    }
    public void setProjectId(String id) {
        this.projectId = id;
    }

    public String getTitle() {return projectTitle;}
    public void setTitle(String title) {this.projectTitle = title;}

    public String getPublishMessage() {
        return publishMessage;
    }
    public void setPublishMessage(String message) {
        this.publishMessage = message;
    }

    public Canvas getCanvas() {
        return canvas;
    }
    public void setCanvas(Canvas canvas) {
        this.canvas = canvas;
    }

    public int getCanvasWidth() {return canvasWidth;}
    public void setCanvasWidth(int width) {this.canvasWidth = width;}

    public int getCanvasHeight() {return canvasHeight;}
    public void setCanvasHeight(int height) {this.canvasHeight = height;}

    public Color getCanvasColour() {return canvasColour;}
    public void setCanvasColour(Color colour) {this.canvasColour = colour;}

    public String getErrorMessage() {return errorMessage;}
    public void setErrorMessage(String errorMessage) {this.errorMessage = errorMessage;}

    public List<String> getLayerNames() {return Collections.unmodifiableList(layerNames);}
    public void setLayerNames(List<String> layerNames) {this.layerNames = new ArrayList<>(layerNames);}

    public String getSelectedLayerName() {return selectedLayerName;}
    public void setSelectedLayerName(String selectedLayerName) {this.selectedLayerName = selectedLayerName;}

    public List<DrawnImage> getImages() {return Collections.unmodifiableList(images);}
    public void setImages(List<DrawnImage> images) {this.images = new ArrayList<>(images);}

    /**
     * The display data for one image layer
     */
    public static class DrawnImage {
        private final BufferedImage image;
        private final int x;
        private final int y;
        private final boolean visible;

        public DrawnImage(BufferedImage image, int x, int y, boolean visible) {
            this.image = image;
            this.x = x;
            this.y = y;
            this.visible = visible;
        }

        public BufferedImage getImage() {return image;}
        public int getX() {return x;}
        public int getY() {return y;}
        public boolean isVisible() {return visible;}
    }

    public String getUserId() {
        return userId;
    }
    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getDisplayName() {
        return displayName;
    }
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }


    public boolean getCanUndo() {
        return canUndo;
    }

    public void setCanUndo(boolean canUndo) {
        this.canUndo = canUndo;
    }

    public boolean getCanRedo() {
        return canRedo;
    }

    public void setCanRedo(boolean canRedo) {
        this.canRedo = canRedo;
    }

    public String getSaveMessage() {
        return saveMessage;
    }

    public void setSaveMessage(String saveMessage) {
        this.saveMessage = saveMessage;
    }
}
