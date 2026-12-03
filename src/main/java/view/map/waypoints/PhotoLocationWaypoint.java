package view.map.waypoints;

import java.awt.*;

import org.jxmapviewer.viewer.DefaultWaypoint;

public class PhotoLocationWaypoint extends DefaultWaypoint {
    public static final double WAYPOINT_RADIUS = 8.0;

    private final Color color;
    private final String tripId;
    private final String photoId;

    public PhotoLocationWaypoint(Color color, String tripId, String photoId, double latitude, double longitude) {
        super(latitude, longitude);
        this.color = color;
        this.tripId = tripId;
        this.photoId = photoId;
    }

    public Color getColor() {
        return color;
    }

    public String getTripId() {
        return tripId;
    }

    public String getPhotoId() {
        return photoId;
    }
}
