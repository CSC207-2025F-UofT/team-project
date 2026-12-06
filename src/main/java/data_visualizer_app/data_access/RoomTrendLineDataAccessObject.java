package data_visualizer_app.data_access;

import data_visualizer_app.entity.DataTable;
import data_visualizer_app.use_case.room.RoomRemoteDataAccessInterface;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RoomTrendLineDataAccessObject implements RoomRemoteDataAccessInterface
{
    private static final String BASE_URL = "https://dataviz-dac47-default-rtdb.firebaseio.com/";
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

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
                oldRoomState.getOldTrendLine(),
                clientTrendLine,
                oldRoomState.getOldGroupCount());

        // Return a copy of the trend line to the room
        this.uploadDataToRoom(roomCode, newTrendLine, oldRoomState.getOldGroupCount() + 1);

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

        return oldRoomState.getOldTrendLine();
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
        try
        {
            // Makes the request
            final HttpResponse<String> response = this.httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            // Imagine if something went wrong and status code is not 200, i.e., it's not OK
            if (response.statusCode() != 200)
            {
                throw new RuntimeException("Firebase GET failed with HTTP " + response.statusCode());
            }

            // Returns raw .json text
            return response.body();
        } catch (IOException | InterruptedException e)
        {
            if (e instanceof InterruptedException)
                Thread.currentThread().interrupt();
            throw new RuntimeException("Network error: " + e.getMessage(), e);
        }
    }

    private RoomState parseRoomDataFromJson(String roomDataInJson)
    {
        // If room does not exist
        if (roomDataInJson == null || roomDataInJson.trim().equals("null") || roomDataInJson.trim().isEmpty())
        {
            return new RoomState(Arrays.asList(0D, 0D), 0);
        }

        // Create the JSON object
        final JSONObject jsonObj = new JSONObject(roomDataInJson);

        // Read the coefficient array
        final JSONArray jsonArray = jsonObj.getJSONArray("coefficients");

        // Transfer the items from the array to the Array List
        final List<Double> oldTrendLine = new ArrayList<>();
        for (int index = 0; index < jsonArray.length(); index++)
        {
            oldTrendLine.add(jsonArray.getDouble(index));
        }

        // Read the count int
        final int oldGroupCount = jsonObj.getInt("count");

        return new RoomState(oldTrendLine, oldGroupCount);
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

    private void uploadDataToRoom(String roomCode, List<Double> newTrendLine, int newGroupCount)
    {
        HttpURLConnection connection = null;

        try
        {
            // Creates a connection with Firebase
            final URL url = new URL(BASE_URL + "rooms/" + roomCode + ".json");
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("PUT");
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setDoOutput(true);

            // Build new room Json
            final JSONObject toUpload = new JSONObject();
            toUpload.put("coefficients", new JSONArray(newTrendLine));
            toUpload.put("count", newGroupCount);

            try (OutputStream os = connection.getOutputStream())
            {
                os.write(toUpload.toString().getBytes(StandardCharsets.UTF_8));
            }

            final int status = connection.getResponseCode();
            if (status != 200)
            {
                throw new RuntimeException("Firebase PUT failed with HTTP " + status);
            }
        } catch (IOException e)
        {
            throw new RuntimeException("Network error updating room " + roomCode + ": " + e.getMessage(), e);
        } finally
        {
            if (connection != null)
            {
                connection.disconnect();
            }
        }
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

    private static class RoomState
    {
        private final List<Double> oldTrendLine;
        private final int oldGroupCount;

        public RoomState(List<Double> oldTrendLine, int oldGroupCount)
        {
            this.oldTrendLine = oldTrendLine;
            this.oldGroupCount = oldGroupCount;
        }

        public List<Double> getOldTrendLine()
        {
            return this.oldTrendLine;
        }

        public int getOldGroupCount()
        {
            return this.oldGroupCount;
        }
    }
}
