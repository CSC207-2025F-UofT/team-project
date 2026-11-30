package interface_adapter.canvas;

import java.awt.*;
import java.util.List;

import entity.Canvas;
import entity.CommunityPost;
import entity.Layer;

/**
 * The state for the Canvas View Model.
 */
public class CanvasState {

    private String projectId;
    private String projectTitle;
    private String publishName;
    private String publishMessage = "";
    private int canvasWidth;
    private int canvasHeight;
    private Canvas canvas;
    private Layer selectedLayer;
    private Color canvasColour;
    private String errorMessage;
    private String userId;
    private String displayName;
    private List<CommunityPost> posts;

    public String getProjectId() {
        return projectId;
    }
    public void setProjectId(String id) {
        this.projectId = id;
    }

    public String getTitle() {return projectTitle;}
    public void setTitle(String title) {this.projectTitle = title;}

    public String getPublishName() {
        return publishName;
    }
    public void setPublishName(String name) {
        this.publishName = name;
    }

    public String getPublishMessage() {
        return publishMessage;
    }
    public void setPublishMessage(String message) {
        this.publishMessage = message;
    }

    public int getCanvasWidth() {return canvasWidth;}
    public void setCanvasWidth(int width) {this.canvasWidth = width;}

    public int getCanvasHeight() {return canvasHeight;}
    public void setCanvasHeight(int height) {this.canvasHeight = height;}

    public Color getCanvasColour() {return canvasColour;}
    public void setCanvasColour(Color colour) {this.canvasColour = colour;}

    public String getErrorMessage() {return errorMessage;}
    public void setErrorMessage(String errorMessage) {this.errorMessage = errorMessage;}

    public Canvas getCanvas() {return canvas;}
    public void setCanvas(Canvas canvas) {this.canvas = canvas;}

    public Layer getselectedLayer() {return selectedLayer;}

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


    public List<CommunityPost> getPosts() {
        return posts;
    }
    public void setPosts(List<CommunityPost> posts) {
        this.posts = posts;
    }
}
