package use_case.get_ephemeris;

import entity.EphemerisData;

import java.util.List;

/**
 * Interactor for the Get Ephemeris Use Case.
 */
public class GetEphemerisInteractor implements GetEphemerisInputBoundary {

    private final CelestialPositionDataAccessInterface dataAccess;
    private final GetEphemerisOutputBoundary outputBoundary;

    public GetEphemerisInteractor(CelestialPositionDataAccessInterface dataAccess,
                                  GetEphemerisOutputBoundary outputBoundary) {
        this.dataAccess = dataAccess;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(GetEphemerisInputData inputData) {
        if (inputData == null) {
            outputBoundary.prepareFailView("Invalid input data.");
            return;
        }

        if (inputData.getObjectName() == null
                || inputData.getObjectName().isBlank()) {
            outputBoundary.prepareFailView("Invalid celestial object.");
            return;
        }

        if (inputData.getLocation() == null
                || !inputData.getLocation().isValid()) {
            outputBoundary.prepareFailView("Invalid observer location.");
            return;
        }

        if (inputData.getStartTime() == null
                || inputData.getEndTime() == null
                || !inputData.getStartTime().isBefore(inputData.getEndTime())) {
            outputBoundary.prepareFailView("Invalid time range.");
            return;
        }

        List<EphemerisData> ephemerisData;
        try {
            ephemerisData = dataAccess.getEphemeris(
                inputData.getObjectName(),
                inputData.getLocation(),
                inputData.getStartTime(),
                inputData.getEndTime()
            );
        } catch (RuntimeException exception) {
            outputBoundary.prepareFailView("Unable to retrieve ephemeris data.");
            return;
        }

        if (ephemerisData == null || ephemerisData.isEmpty()) {
            outputBoundary.prepareFailView("No ephemeris data found.");
            return;
        }

        outputBoundary.prepareSuccessView(
                new GetEphemerisOutputData(ephemerisData)
        );
    }
}
