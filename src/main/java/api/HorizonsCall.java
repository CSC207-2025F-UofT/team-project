package api;

import java.io.IOException;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class HorizonsCall implements HorizonsCallBoundary {
    private static final String API_URL = "https://ssd.jpl.nasa.gov/api/horizons.api";
    private static final String VERSION = "signature.version";
    private static final String CURRENT_VERSION = "1.2";
    private static final String RESULT = "result";
    private static final String COMMAND = "command";

    @Override
    public String getBodySearch(String command) {
        final OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        final Request request = new Request.Builder()
                .url(String.format("%s", API_URL))
                .addHeader(COMMAND, command)
                .build();

        try {
            final Response response = client.newCall(request).execute();
            final JSONObject responseBody = new JSONObject(response.body().string());

            if (responseBody.getString(VERSION).equals(CURRENT_VERSION)) {
                return responseBody.getString(RESULT);
            }
        }
        catch (IOException | JSONException event) {
            throw new RuntimeException(event);
        }
        return "";
    }

    @Override
    public String getEphemerisData(String command, String startTime, String endTime, String longitude, String latitude) {
        return "";
    }
}
