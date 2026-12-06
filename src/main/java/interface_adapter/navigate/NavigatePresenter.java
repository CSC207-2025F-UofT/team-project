package interface_adapter.navigate;

import entity.GameStatus;
import interface_adapter.ViewManagerModel;
import interface_adapter.hud.HudState;
import interface_adapter.hud.HudViewModel;
import interface_adapter.result.ResultState;
import interface_adapter.result.ResultViewModel;
import use_case.navigate.MapOutputData;
import use_case.navigate.NavigateOutputBoundary;
import use_case.navigate.NavigateOutputData;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows what the navigate use case did: refreshes the stats after a walk,
 * opens the location screen (or the result screen if the walk lost the
 * game), redraws the map, and reports refused walks.
 */
public class NavigatePresenter implements NavigateOutputBoundary {

    private final HudViewModel hudViewModel;
    private final MapViewModel mapViewModel;
    private final LocationViewModel locationViewModel;
    private final ResultViewModel resultViewModel;
    private final ViewManagerModel viewManagerModel;

    public NavigatePresenter(HudViewModel hudViewModel, MapViewModel mapViewModel,
                             LocationViewModel locationViewModel, ResultViewModel resultViewModel,
                             ViewManagerModel viewManagerModel) {
        this.hudViewModel = hudViewModel;
        this.mapViewModel = mapViewModel;
        this.locationViewModel = locationViewModel;
        this.resultViewModel = resultViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(NavigateOutputData output) {
        HudState hud = new HudState(hudViewModel.getState());
        hud.setEnergy(output.energy());
        hud.setSanity(output.sanity());
        hud.setAcademicSurvival(output.academicSurvival());
        hud.setMoney(output.money());
        hudViewModel.setState(hud);
        hudViewModel.firePropertyChanged();

        if (output.status() != GameStatus.IN_PROGRESS) {
            ResultState result = ResultState.forFinishedGame(output.status(), output.energy(),
                    output.sanity(), output.academicSurvival());
            result.setLastEvent("You set off for " + output.locationName()
                    + " and collapsed from exhaustion on the way.");
            resultViewModel.setState(result);
            resultViewModel.firePropertyChanged();
            viewManagerModel.setState(resultViewModel.getViewName());
            viewManagerModel.firePropertyChanged();
            return;
        }

        String arrivalMessage = "You walked here (-" + output.energySpent() + " Energy).";
        if (output.energySpent() == 0) {
            arrivalMessage = "You are already here.";
        }
        locationViewModel.setState(new LocationState(output.locationId(), output.locationName(),
                output.description(), arrivalMessage));
        locationViewModel.firePropertyChanged();
        viewManagerModel.setState(locationViewModel.getViewName());
        viewManagerModel.firePropertyChanged();
    }

    @Override
    public void prepareMapView(MapOutputData output) {
        List<MapState.Building> buildings = new ArrayList<MapState.Building>();
        for (MapOutputData.Building building : output.buildings()) {
            buildings.add(new MapState.Building(building.id(), building.name(), building.closedReason()));
        }
        mapViewModel.setState(new MapState(output.currentLocationId(), output.travelEnergyCost(),
                buildings, ""));
        mapViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        mapViewModel.setState(mapViewModel.getState().withError(errorMessage));
        mapViewModel.firePropertyChanged(MapViewModel.ERROR_PROPERTY);
    }
}
