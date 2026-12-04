package api;

import java.io.IOException;

import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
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
                return responseBody.getString(RESULT); // .replaceAll("(?m)\\h+$", "");
            }
        } catch (IOException | JSONException event) {
            throw new RuntimeException(event);
        }

        return "";
    }

    @Override
    public String getEphemerisData(String command, String startTime,
                                   String endTime, String longitude,
                                   String latitude) {

        OkHttpClient client = new OkHttpClient();

        HttpUrl url = HttpUrl.parse(API_URL).newBuilder()
                .addQueryParameter("format", "text")
                .addQueryParameter("COMMAND", "'" + command + "'")
                .addQueryParameter("MAKE_EPHEM", "'YES'")
                .addQueryParameter("OBJ_DATA", "'NO'")
                .addQueryParameter("EPHEM_TYPE", "'OBSERVER'")
                .addQueryParameter("CENTER", "'coord@399'")
                .addQueryParameter("SITE_COORD",
                        "'" + longitude + "," + latitude + ",0'")
                .addQueryParameter("START_TIME", "'" + startTime + "'")
                .addQueryParameter("STOP_TIME", "'" + endTime + "'")
                .addQueryParameter("STEP_SIZE", "'60m'")
                .addQueryParameter("QUANTITIES", "'4'")
                .addQueryParameter("CSV_FORMAT", "'YES'")
                .build();

        Request request = new Request.Builder()
                .url(url)
                .build();

        try (Response response = client.newCall(request).execute()) {

            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("NASA Horizons request failed.");
            }

            String result = response.body().string();

            if (!result.contains("$$SOE") || !result.contains("$$EOE")) {
                throw new IllegalStateException(
                        "No ephemeris table returned: " + result
                );
            }

            return result;
        }
        catch (IOException e) {
            throw new RuntimeException("Error retrieving ephemeris data.", e);
        }
    }
}
