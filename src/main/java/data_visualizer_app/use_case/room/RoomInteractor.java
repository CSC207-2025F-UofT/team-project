package data_visualizer_app.use_case.room;

import data_visualizer_app.entity.DataTable;
import data_visualizer_app.entity.WorkingSet;
import data_visualizer_app.interface_adapter.room.RoomOutputBoundary;

import java.util.List;

public class RoomInteractor implements RoomInputBoundary
{
    private final RoomOutputBoundary roomPresenter;
    private final RoomWorkingSetDataAccessInterface roomWorkingSetDAO;
    private final RoomRemoteDataAccessInterface roomTrendLineDAO;

    public RoomInteractor(RoomWorkingSetDataAccessInterface roomWorkingSetDAO,
                          RoomRemoteDataAccessInterface roomTrendLineDAO,
                          RoomOutputBoundary roomPresenter)
    {
        this.roomWorkingSetDAO = roomWorkingSetDAO;
        this.roomTrendLineDAO = roomTrendLineDAO;
        this.roomPresenter = roomPresenter;
    }

    @Override
    public void executeJoinUpdateRoom(RoomInputData roomCodePayload)
    {
        final String roomCode = roomCodePayload.getRoomCode();

        // Check for Invalid Room Code
        if (this.isInvalidRoomCode(roomCode))
        {
            this.roomPresenter.prepareFailView("Invalid Room Code: Room codes must start with a lowercase letter " +
                    "and only contain lowercase letters and numbers!");
            return;
        }

        // Check for invalid WorkingSet Entity
        final WorkingSet currentWorkingSet = this.roomWorkingSetDAO.getWorkingSet();
        if (!isValidWorkingSet(currentWorkingSet))
        {
            this.roomPresenter.prepareFailView("Empty Working Set: Import a CSV file first!");
            return;
        }

        // Check for empty DataTable
        final DataTable currentDataTable = currentWorkingSet.getData();
        if (!isDataTableNonEmpty(currentDataTable))
        {
            this.roomPresenter.prepareFailView("Empty Data Table: Data Table is empty!");
            return;
        }

        // Request newest trend line
        final List<Double> trendLineCoefficients =
                this.roomTrendLineDAO.computeAndUpdateRoomTrendLine(
                        roomCode,
                        currentDataTable,
                        roomCodePayload.getXAxis(),
                        roomCodePayload.getYAxis());

        final RoomOutputData trendLinePayload = new RoomOutputData(roomCode, trendLineCoefficients);
        this.roomPresenter.prepareSuccessView(trendLinePayload);
    }

    @Override
    public void executeSyncRoom(RoomInputData roomDataPayload)
    {
        final String roomCode = roomDataPayload.getRoomCode();

        // Check for Invalid Room Code
        if (this.isInvalidRoomCode(roomCode))
        {
            this.roomPresenter.prepareFailView("Invalid Room Code: Room codes must start with a lowercase letter " +
                    "and only contain lowercase letters and numbers!");
            return;
        }

        // Request newest trend line
        final List<Double> trendLineCoefficients =
                this.roomTrendLineDAO.syncRoomTrendLine(roomCode);

        final RoomOutputData trendLinePayload = new RoomOutputData(roomCode, trendLineCoefficients);
        this.roomPresenter.prepareSuccessView(trendLinePayload);
    }

    @Override
    public void executeLeaveRoom(RoomInputData roomCodePayload)
    {
        // Assume in valid room, as if not, one cannot access the Leave Room feature.
        // Check added for "extra" safety measure

        final String roomCode = roomCodePayload.getRoomCode();
        // Check for Invalid Room Code
        if (this.isInvalidRoomCode(roomCode))
        {
            this.roomPresenter.prepareFailView("Invalid Room Code: Room codes must start with a lowercase letter " +
                    "and only contain lowercase letters and numbers!");
            return;
        }

        // Do some DAO magic here
        this.roomTrendLineDAO.leaveRoom(roomCode);

        final RoomOutputData roomCodeOutboundPayload = new RoomOutputData(roomCode);
        this.roomPresenter.prepareSuccessView(roomCodeOutboundPayload);
    }

    private boolean isInvalidRoomCode(String roomCode)
    {
        return roomCode == null || !roomCode.matches("^[a-z][a-z0-9]*$");
    }

    private boolean isValidWorkingSet(WorkingSet workingSet)
    {
        return workingSet != null && workingSet.getData() != null;
    }

    private boolean isDataTableNonEmpty(DataTable currentDataTable)
    {
        return !currentDataTable.isEmpty();
    }
}
