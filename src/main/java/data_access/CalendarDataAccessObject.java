package data_access;

import okhttp3.*;
import use_case.doctor_calendar.ViewDoctorCalendarDataAccessInterface;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;

import java.io.IOException;
import java.util.Objects;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;


public class CalendarDataAccessObject implements ViewDoctorCalendarDataAccessInterface {
    private static final String API_URL = "https://api.cal.com/v2/bookings";
    private static final String STATUS_CODE = "status_code";
    private static final String LIMIT = "limit";
    private static final String LIMIT_PARAMETER = "50";
    private static final String ATTENDEE_NAME = "attendeeName";
    private static final String AUTHORIZATION = "Authorization";
    private static final String TOKEN = "token";
    private static final String API_VERSION = "cal-api-version";
    private static final String API_VERSION_PARAMETER = "2026-05-01";
    private static final String DATA = "data";
    private static final int SUCCESS_CODE = 200;

    public static String getAPIToken() {
        return System.getenv(TOKEN);
    }

    @Override
    public HashMap<LocalDate, List<String[]>> getAppointmentMap(String doctorUsername, YearMonth selectedMonth) {
        final OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        final HttpUrl url = Objects.requireNonNull(HttpUrl.parse(API_URL)).newBuilder()
                .addQueryParameter(LIMIT, LIMIT_PARAMETER)
                .addQueryParameter(ATTENDEE_NAME, doctorUsername)
                .build();
        final Request request = new Request.Builder()
                .url(url)
                .addHeader(AUTHORIZATION,getAPIToken())
                .addHeader(API_VERSION, API_VERSION_PARAMETER)
                .build();
        try{
            final Response response = client.newCall(request).execute();
            final JSONObject responseBody = new JSONObject(response.body().string());

            if (responseBody.getInt(STATUS_CODE) == SUCCESS_CODE) {
                final JSONObject grade = responseBody.getJSONObject(DATA);

            }
        }
        catch (IOException | JSONException event) {
            throw new RuntimeException(event);
        }

        return new HashMap<>();
    }

    @Override
    public Boolean existsAppointment(String doctorUsername) {
        return null;
    }
}
