package interface_adapter.map;

import java.awt.*;
import java.util.List;

public record RouteData(Color color, String tripId, List<RoutePoint> points) {
}
