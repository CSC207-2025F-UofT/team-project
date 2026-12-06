package data_visualizer_app.use_case.room;

import data_visualizer_app.data_access.RoomTrendLineDataAccessObject;
import data_visualizer_app.entity.DataTable;
import data_visualizer_app.entity.WorkingSet;
import data_visualizer_app.interface_adapter.room.RoomOutputBoundary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

class RoomInteractorTest
{
    private WorkingSet workingSet1, workingSet2, workingSet3, workingSetEmpty;
    private RoomRemoteDataAccessInterface roomTrendLineDAO;

    private RoomInputBoundary roomInteractor;

    private static final String TEST_UUID = UUID.randomUUID().toString().replace("-", "");

    @BeforeEach
    void setUp()
    {
        this.workingSet1 = new WorkingSet(new DataTable(
                List.of("force_N", "extension_cm", "group"),
                List.of(List.of(0.5, 2.1, 1.0),
                        List.of(1.0, 3.8, 2.0),
                        List.of(1.5, 6.1, 1.0))));
        this.workingSet2 = new WorkingSet(new DataTable(
            List.of("force_N", "extension_cm", "group"),
            List.of(List.of(1.0, 5.2, 2.0),
                    List.of(2.0, 9.8, 2.0),
                    List.of(3.0, 15.0, 2.0))));
        this.workingSet3 = new WorkingSet(new DataTable(
                List.of("force_N", "extension_cm", "group"),
                List.of(List.of(0.2, 1.5, 3.0),
                        List.of(1.2, 4.5, 3.0),
                        List.of(2.2, 8.7, 3.0))));
        this.workingSetEmpty = new WorkingSet(new DataTable(new ArrayList<>(), new ArrayList<>()));

        this.roomTrendLineDAO = new RoomTrendLineDataAccessObject();
    }

    @Test
    void successfulRun()
    {
        this.roomInteractor = new RoomInteractor(() -> workingSet1,
                this.roomTrendLineDAO,
                new RoomOutputBoundary()
                {
                    @Override
                    public void prepareSuccessView(RoomOutputData payload)
                    {
                        System.out.println(payload.getTrendLine());
                    }

                    @Override
                    public void prepareFailView(String msg)
                    {
                        // Not expecting failure
                        System.out.println(msg);
                    }
                });

        final RoomInputData testInputPayload = new RoomInputData(
                this.roomCodeGenerator("singlerun"),
                "force_N",
                "extension_cm");

        roomInteractor.executeJoinUpdateRoom(testInputPayload);
    }

    @Test
    void failRoomCode()
    {
        this.roomInteractor = new RoomInteractor(() -> workingSet1,
                this.roomTrendLineDAO,
                new RoomOutputBoundary()
                {
                    @Override
                    public void prepareSuccessView(RoomOutputData payload)
                    {
                        // Not expected success
                        System.out.println(payload.getTrendLine());
                    }

                    @Override
                    public void prepareFailView(String msg)
                    {
                        System.out.println(msg);
                    }
                });

        final RoomInputData testInputPayload = new RoomInputData("1-*)(",
                "force_N",
                "extension_cm");

        roomInteractor.executeJoinUpdateRoom(testInputPayload);
    }

    @Test
    void failEmptyWorkingSet()
    {
        this.roomInteractor = new RoomInteractor(() -> null,
                this.roomTrendLineDAO,
                new RoomOutputBoundary()
                {
                    @Override
                    public void prepareSuccessView(RoomOutputData payload)
                    {
                        // Not expected success
                        System.out.println(payload.getTrendLine());
                    }

                    @Override
                    public void prepareFailView(String msg)
                    {
                        System.out.println(msg);
                    }
                });

        final RoomInputData testInputPayload = new RoomInputData("failworkingset",
                "force_N",
                "extension_cm");

        roomInteractor.executeJoinUpdateRoom(testInputPayload);
    }

    @Test
    void failEmptyDataTable()
    {
        this.roomInteractor = new RoomInteractor(() -> workingSetEmpty,
                this.roomTrendLineDAO,
                new RoomOutputBoundary()
                {
                    @Override
                    public void prepareSuccessView(RoomOutputData payload)
                    {
                        // Not expected success
                        System.out.println(payload.getTrendLine());
                    }

                    @Override
                    public void prepareFailView(String msg)
                    {
                        System.out.println(msg);
                    }
                });

        final RoomInputData testInputPayload = new RoomInputData("failemptydatatable",
                "force_N",
                "extension_cm");

        roomInteractor.executeJoinUpdateRoom(testInputPayload);
    }

    @Test
    void successfulMultiRuns()
    {
        this.roomInteractor = new RoomInteractor(() -> workingSet1,
                this.roomTrendLineDAO,
                new RoomOutputBoundary()
                {
                    @Override
                    public void prepareSuccessView(RoomOutputData payload)
                    {
                        System.out.println(payload.getTrendLine());
                    }

                    @Override
                    public void prepareFailView(String msg)
                    {
                        // Not expecting failure
                        System.out.println(msg);
                    }
                });

        final RoomInputData testInputPayload = new RoomInputData(
                this.roomCodeGenerator("multirun"),
                "force_N",
                "extension_cm");

        roomInteractor.executeJoinUpdateRoom(testInputPayload);

        this.roomInteractor = new RoomInteractor(() -> workingSet2,
                this.roomTrendLineDAO,
                new RoomOutputBoundary()
                {
                    @Override
                    public void prepareSuccessView(RoomOutputData payload)
                    {
                        System.out.println(payload.getTrendLine());
                    }

                    @Override
                    public void prepareFailView(String msg)
                    {
                        // Not expecting failure
                        System.out.println(msg);
                    }
                });

        roomInteractor.executeJoinUpdateRoom(testInputPayload);

        this.roomInteractor = new RoomInteractor(() -> workingSet3,
                this.roomTrendLineDAO,
                new RoomOutputBoundary()
                {
                    @Override
                    public void prepareSuccessView(RoomOutputData payload)
                    {
                        System.out.println(payload.getTrendLine());
                    }

                    @Override
                    public void prepareFailView(String msg)
                    {
                        // Not expecting failure
                        System.out.println(msg);
                    }
                });

        roomInteractor.executeJoinUpdateRoom(testInputPayload);
    }

    String roomCodeGenerator(String type)
    {
        return type + TEST_UUID;
    }
}
