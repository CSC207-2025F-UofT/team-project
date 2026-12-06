package use_case.map;

import use_case.map.output_data.LocationDetailsOutputData;
import use_case.map.output_data.MapOutputData;
import use_case.map.output_data.TripOptionsOutputData;

class CapturingMapPresenter implements MapOutputBoundary {
    MapOutputData map;
    TripOptionsOutputData tripOptions;
    LocationDetailsOutputData locationDetails;
    String error;

    @Override
    public void presentMap(MapOutputData data) {
        map = data;
    }

    @Override
    public void presentTripOptions(TripOptionsOutputData data) {
        tripOptions = data;
    }

    @Override
    public void presentLocationDetails(LocationDetailsOutputData data) {
        locationDetails = data;
    }

    @Override
    public void presentError(String message) {
        error = message;
    }
}
