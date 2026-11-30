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
    private static final String VERSION = "signature/version";
    private static final String RESULT = "result";

    @Override
    public String getBodySearch(String command) {
        return "";
    }

    @Override
    public String getEphemerisData(String command, String startTime, String endTime, String longitude, String latitude) {
        return "";
    }
}
