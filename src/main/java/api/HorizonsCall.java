package api;

import java.io.IOException;

import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.HttpUrl;
import okhttp3.Response;

public class HorizonsCall implements HorizonsCallBoundary {
    private static final String API_URL = "https://ssd.jpl.nasa.gov/api/horizons.api";
    private static final String RESULT = "result";
    private static final String COMMAND = "COMMAND";

    @Override
    public String getBodySearch(String command) {
        final OkHttpClient client = new OkHttpClient();
        final HttpUrl url = HttpUrl.parse(API_URL).newBuilder()
                .addQueryParameter(COMMAND, "'" + command + "'")
                .build();

        final Request request = new Request.Builder()
                .url(url)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                return "";
            }

            final JSONObject responseBody = new JSONObject(response.body().string());
            final String version = responseBody.getJSONObject("signature").optString("version", "");

            if (!version.isEmpty() && responseBody.has(RESULT)) {
                return responseBody.getString(RESULT).replaceAll("(?m)\\h+$", "");
            }
        } catch (IOException | JSONException event) {
            throw new RuntimeException(event);
        }

        return "";
    }

    @Override
    public String getEphemerisData(String command, String startTime, String endTime, String longitude, String latitude) {
        return "";
    }
}
