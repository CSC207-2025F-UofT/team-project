package use_case.map.output_data;

import java.util.List;

public record MapOutputData(List<TripRoute> routes, TripSummary selectedTrip) {
}
