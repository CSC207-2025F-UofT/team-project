package use_case.map.output_data;

import java.util.List;

public record TripRoute(String tripId, List<TripPoint> points ) {
}
