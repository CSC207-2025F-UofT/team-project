package use_case.map;

import use_case.map.output_data.LocationDetailsOutputData;
import use_case.map.output_data.MapOutputData;
import use_case.map.output_data.TripOptionsOutputData;

public interface MapOutputBoundary {
    void presentMap(MapOutputData data);

    void presentTripOptions(TripOptionsOutputData data);

    void presentLocationDetails(LocationDetailsOutputData data);

    void presentError(String message);
}
