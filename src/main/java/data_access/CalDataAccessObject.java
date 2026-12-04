package data_access;

import entity.Appointment;
import okhttp3.*;
import use_case.doctor_calendar.ViewDoctorCalendarDataAccessInterface;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.util.*;

import java.io.IOException;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;


public class CalDataAccessObject implements ViewDoctorCalendarDataAccessInterface {
    private static final String API_URL = "https://api.cal.com/v2/bookings";
    private static final String STATUS_CODE = "status_code";
    private static final String LIMIT = "limit";
    private static final String LIMIT_PARAMETER = "100";
    private static final String ATTENDEE_NAME = "attendeeName";
    private static final String AUTHORIZATION = "Authorization";
    private static final String TOKEN = "token";
    private static final String API_VERSION = "cal-api-version";
    private static final String API_VERSION_PARAMETER = "2026-05-01";
    private static final String DATA = "data";
    private static final String HOSTS = "hosts";
    private static final String NAME = "name";
    private static final String EMAIL = "email";
    private static final String DESCRIPTION = "description";
    private static final String ATTENDEES = "attendees";
    private static final String START = "start";
    private static final String END = "end";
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
                final JSONArray data = responseBody.getJSONArray(DATA);
                final Appointment[] allAppointments= new Appointment[data.length()];
                for (int i = 0; i < data.length(); i++){
                    final JSONObject eachAppointment = data.getJSONObject(i);
                    LocalDateTime start = OffsetDateTime.parse(eachAppointment.getString(START)).toLocalDateTime();
                    LocalDateTime end = OffsetDateTime.parse(eachAppointment.getString(END)).toLocalDateTime();
                    final Appointment appointment = new Appointment(
                            eachAppointment.getJSONArray(HOSTS).getJSONObject(0).getString(NAME),
                            eachAppointment.getJSONArray(ATTENDEES).getJSONObject(0).getString(NAME),
                            start,
                            end,
                            eachAppointment.getJSONArray(HOSTS).getJSONObject(0).getString(EMAIL),
                            eachAppointment.getString(DESCRIPTION));
                    allAppointments[i] = appointment;
                }

                Arrays.sort(allAppointments, Comparator.comparing(Appointment::getDateTime));

                HashMap<LocalDate, List<String[]>> appointmentMap = new HashMap<>();
                for (Appointment appointment : allAppointments ){
                    LocalDate startDate =appointment.getDateTime().toLocalDate();
                    String[] info = {appointment.getTitle(), appointment.getDetail()};
                    if (!appointmentMap.containsKey(startDate)) {
                        List<String[]> dayList = new ArrayList<>();
                        dayList.add(info);
                        appointmentMap.put(startDate, dayList);
                    }
                    else{
                        appointmentMap.get(startDate).add(info);
                        }
                }
                return appointmentMap;
            }
            else{
                throw new RuntimeException(responseBody.getString("message"));
            }
        }
        catch (IOException | JSONException event) {
            throw new RuntimeException(event);
        }
    }

    @Override
    public Boolean existsAppointment(String doctorUsername) {
        final OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        final HttpUrl url = Objects.requireNonNull(HttpUrl.parse(API_URL)).newBuilder()
                .addQueryParameter(LIMIT, LIMIT_PARAMETER)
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
                final JSONArray data = responseBody.getJSONArray(DATA);
                return !data.isEmpty();
            }
            else{
                throw new RuntimeException(responseBody.getString("message"));
            }
        }
        catch (IOException | JSONException event) {
            throw new RuntimeException(event);
        }
    }
}
