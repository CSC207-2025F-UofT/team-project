package data_visualizer_app.data_access;

import data_visualizer_app.entity.DataTable;
import data_visualizer_app.use_case.room.RoomRemoteDataAccessInterface;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

public class RoomTrendLineDataAccessObject implements RoomRemoteDataAccessInterface
{
    private static final String BASE_URL = "https://dataviz-dac47-default-rtdb.firebaseio.com/";
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final UUID clientUUID = UUID.randomUUID();

    @Override
    public List<Double> computeAndUpdateRoomTrendLine(String roomCode,
                                                      DataTable dataTable,
                                                      String xAxis,
                                                      String yAxis)
    {
        // Ask for current room data
        final String roomDataInJson = this.requestDataFromRoom(roomCode);

        RoomState oldRoomState = this.parseRoomDataFromJson(roomDataInJson);

        // Compute client's trend line
        final List<Double> clientTrendLine = this.computeClientTrendLine(dataTable, xAxis, yAxis);

        // Compute room's new average trend line
        final List<Double> newTrendLine = this.computeNewRoomTrendLine(
                oldRoomState.getTrendLine(),
                clientTrendLine,
                oldRoomState.getGroupCount());

        // Upload a copy of the trend line to the room
        this.uploadNewTrendLineToRoom(roomCode, newTrendLine);

        // Upload a copy of the client's trend line to the room
        this.uploadClientTrendLineToRoom(roomCode, clientTrendLine);

        // Return a copy of the trend line to the interactor
        return newTrendLine;
    }

    @Override
    public List<Double> syncRoomTrendLine(String roomCode)
    {
        // Ask for current room data
        // Ask for current room data
        final String roomDataInJson = this.requestDataFromRoom(roomCode);

        RoomState oldRoomState = this.parseRoomDataFromJson(roomDataInJson);

        return oldRoomState.getTrendLine();
    }


    /*
    Return true if leave room execution is successful, false otherwise.
     */
    @Override
    public void leaveRoom(String roomCode)
    {
        // Delete this client from the room
        this.deleteDataToFirebase("rooms/" + roomCode + "/groups/" + clientUUID);

        // Fetch the rest of the group
        final String roomDataInJson = this.requestDataFromRoom(roomCode);

        // If room no longer exists
        if (roomDataInJson == null || roomDataInJson.trim().equals("null") || roomDataInJson.trim().isEmpty())
        {
            this.deleteDataToFirebase("rooms/" + roomCode);
        }

        RoomState roomState = this.parseRoomDataFromJson(roomDataInJson);

        // If no groups left in room
        if (roomState.getGroups().isEmpty())
        {
            this.deleteDataToFirebase("rooms/" + roomCode);
        }

        // Compute new trend line
        final List<Double> newTrendLine = this.computeNewRoomTrendLine(
                roomState.getTrendLine().size(),
                roomState.getGroups());

        // putDataToFirebase
        this.uploadNewTrendLineToRoom(roomCode, newTrendLine);
    }

    private String requestDataFromRoom(String roomCode)
    {
        // Builds the room URL to be requested from
        final String roomURL = BASE_URL + "rooms/" + roomCode + ".json";

        // Builds the request object that "gets" data from roomURL
        final HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(roomURL))
                .GET()
                .build();

        // Try and make the request
        return this.makeHttpRequest(request, "GET");
    }

    private RoomState parseRoomDataFromJson(String roomDataInJson)
    {
        // If room does not exist
        if (roomDataInJson == null || roomDataInJson.trim().equals("null") || roomDataInJson.trim().isEmpty())
        {
            return new RoomState(Arrays.asList(0D, 0D), new HashMap<>());
        }

        // Create the JSON object
        final JSONObject jsonObj = new JSONObject(roomDataInJson);

        // Read the coefficient array
        final List<Double> oldTrendLine = new ArrayList<>();

        if (jsonObj.has("coefficients") && !jsonObj.isNull("coefficients"))
        {
            final JSONArray jsonArray = jsonObj.getJSONArray("coefficients");

            // Transfer the items from the array to the Array List
            for (int index = 0; index < jsonArray.length(); index++)
            {
                oldTrendLine.add(jsonArray.getDouble(index));
            }
        }

        // Read existing groups in the room
        final Map<String, List<Double>> groups = new HashMap<>();

        if (jsonObj.has("groups") && !jsonObj.isNull("groups"))
        {
            final JSONObject groupsObj = jsonObj.getJSONObject("groups");
            for (String groupUUID : groupsObj.keySet())
            {
                final JSONArray groupTrendLineObj = groupsObj.getJSONArray(groupUUID);
                final List<Double> groupTrendLine = new ArrayList<>();
                for (int i = 0; i < groupTrendLineObj.length(); i++)
                {
                    groupTrendLine.add(groupTrendLineObj.getDouble(i));
                }
                groups.put(groupUUID, groupTrendLine);
            }
        }

        return new RoomState(oldTrendLine, groups);
    }

    private List<Double> computeClientTrendLine(DataTable dataTable,
                                                String xAxis,
                                                String yAxis)
    {
        final int xColumnIndex = dataTable.indexOf(xAxis);
        final int yColumnIndex = dataTable.indexOf(yAxis);

        final double xBar = this.computeMeanAtColumn(dataTable, xColumnIndex);
        final double yBar = this.computeMeanAtColumn(dataTable, yColumnIndex);

        final double slope = this.computeLinearSlope(dataTable, xColumnIndex, xBar, yColumnIndex, yBar);
        final double yInt = this.computeYIntercept(xBar, yBar, slope);

        return Arrays.asList(yInt, slope);
    }


    // Computes new trend line after joining the room
    private List<Double> computeNewRoomTrendLine(List<Double> oldTrendLine,
                                                 List<Double> clientTrendLine,
                                                 int oldGroupCount)
    {
        if (oldTrendLine.size() != clientTrendLine.size())
        {
            throw new IllegalArgumentException("Polynomial degree mismatch: " +
                    "The number of coefficients in the old room trend line and the client trend line disagree!");
        }

        final List<Double> newTrendLine = new ArrayList<>();

        for (int coefficientIndex = 0; coefficientIndex < oldTrendLine.size(); coefficientIndex++)
        {
            double coefficient = oldTrendLine.get(coefficientIndex);
            double clientCoefficient = clientTrendLine.get(coefficientIndex);


            coefficient *= oldGroupCount;
            coefficient += clientCoefficient;
            coefficient /= (oldGroupCount + 1);

            // Use .add(index, item) for "extra" safety measure
            newTrendLine.add(coefficientIndex, coefficient);
        }

        return newTrendLine;
    }

    // Computes new trend line after leaving the room
    private List<Double> computeNewRoomTrendLine(int coefficientCount, Map<String, List<Double>> groups)
    {
        // Assumes no polynomial degree mismatch

        final List<Double> newTrendLine = new ArrayList<>();

        if (groups == null || groups.isEmpty())
        {
            return newTrendLine;
        }

        for (int coefficientIndex = 0; coefficientIndex < coefficientCount; coefficientIndex++)
        {
            double coefficient = 0D;
            for (List<Double> groupTrendLine : groups.values())
            {
                coefficient += groupTrendLine.get(coefficientIndex);
            }

            coefficient /= groups.size();
            // Use .add(index, item) for "extra" safety measure
            newTrendLine.add(coefficientIndex, coefficient);
        }

        return newTrendLine;
    }

    private void uploadNewTrendLineToRoom(String roomCode, List<Double> newTrendLine)
    {
        final String trendLinePayload = new JSONArray(newTrendLine).toString();

        this.putDataToFirebase("rooms/" + roomCode + "/coefficients", trendLinePayload);
    }

    private void uploadClientTrendLineToRoom(String roomCode, List<Double> clientTrendLine)
    {
        final String jsonPayload = new JSONArray(clientTrendLine).toString();

        this.putDataToFirebase("rooms/" + roomCode + "/groups/" + clientUUID, jsonPayload);
    }

    private double computeLinearSlope(DataTable dataTable,
                                      int xColumnIndex,
                                      double xBar,
                                      int yColumnIndex,
                                      double yBar)
    {
        final double numerator = this.computeDeviationProductSum(dataTable, xColumnIndex, xBar, yColumnIndex, yBar);
        final double denominator = this.computeDeviationProductSum(dataTable, xColumnIndex, xBar);

        if (denominator <= 0D)
        {
            return 0D;
        }

        return numerator / denominator;
    }

    private double computeYIntercept(double xBar, double yBar, double slope)
    {
        return yBar - (xBar * slope);
    }

    private double computeMeanAtColumn(DataTable dataTable,
                                       int columnIndex)
    {
        double sum = 0D;
        int count = 0;

        for (List<Double> row : dataTable.getRows())
        {
            double valueAtColumn = row.get(columnIndex);
            sum += valueAtColumn;
            count++;
        }

        if (count == 0)
            return 0D;

        return sum / count;
    }

    private double computeDeviationProductSum(DataTable dataTable,
                                              int xColumnIndex,
                                              double xBar,
                                              int yColumnIndex,
                                              double yBar)
    {
        double sum = 0D;

        for (List<Double> row : dataTable.getRows())
        {
            final double xAtColumn = row.get(xColumnIndex);
            final double yAtColumn = row.get(yColumnIndex);

            final double xDeviation = xAtColumn - xBar;
            final double yDeviation = yAtColumn - yBar;

            sum += (xDeviation * yDeviation);
        }

        return sum;
    }

    private double computeDeviationProductSum(DataTable dataTable,
                                              int columnIndex,
                                              double bar)
    {
        return this.computeDeviationProductSum(dataTable, columnIndex, bar, columnIndex, bar);
    }

    private void putDataToFirebase(String path, String jsonPayload)
    {
        final String url = BASE_URL + path + ".json";

        final HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        this.makeHttpRequest(request, "PUT");
    }

    private void deleteDataToFirebase(String path)
    {
        final String url = BASE_URL + path + ".json";

        final HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .DELETE()
                .build();

        this.makeHttpRequest(request, "DELETE");
    }

    private String makeHttpRequest(HttpRequest request, String type)
    {
        try
        {
            final HttpResponse<String> response = this.httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200)
            {
                throw new RuntimeException("Firebase " + type + " failed with HTTP " + response.statusCode());
            }

            return response.body();
        } catch (IOException | InterruptedException e)
        {
            if (e instanceof InterruptedException)
            {
                Thread.currentThread().interrupt();
            }
            throw new RuntimeException("Network error " + type + "ING: " + e.getMessage(), e);
        }
    }

    private static class RoomState
    {
        private final List<Double> trendLine;
        private final int groupCount;
        private final Map<String, List<Double>> groups;

        public RoomState(List<Double> trendLine, Map<String, List<Double>> groups)
        {
            this.trendLine = trendLine;
            this.groups = groups;
            this.groupCount = groups.size();
        }

        public List<Double> getTrendLine()
        {
            return this.trendLine;
        }

        public int getGroupCount()
        {
            return this.groupCount;
        }

        public Map<String, List<Double>> getGroups()
        {
            return this.groups;
        }
    }
}
