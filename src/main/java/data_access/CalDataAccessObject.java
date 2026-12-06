package data_access;

import entity.Appointment;
import okhttp3.*;
import use_case.book_appointment.BookAppointmentDataAccessInterface;
import use_case.doctor_calendar.ViewDoctorCalendarDataAccessInterface;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.*;

import java.io.IOException;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;


public class CalDataAccessObject implements ViewDoctorCalendarDataAccessInterface,
        BookAppointmentDataAccessInterface {
    private static final String API_URL = "https://api.cal.com/v2/bookings";
    private static final String STATUS_CODE = "status_code";
    private static final String LIMIT = "limit";
    private static final String LIMIT_PARAMETER = "100";
    private static final String AUTHORIZATION = "Authorization";
    private static final String TOKEN = "token";
    private static final String API_VERSION = "cal-api-version";
    private static final String API_VERSION_PARAMETER = "2026-05-01";
    private static final String DATA = "data";
    private static final String NAME = "name";
    private static final String EMAIL = "email";
    private static final String DESCRIPTION = "description";
    private static final String ATTENDEES = "attendees";
    private static final String START = "start";
    private static final String END = "end";
    private static final int SUCCESS_CODE = 200;
    private static final String EVENT_TYPE_ID = "eventTypeId";
    private static final String ATTENDEE = "attendee";
    private static final String TIME_ZONE = "timeZone";
    private static final String BOOKING_FIELDS_RESPONSES = "bookingFieldsResponses";
    private static final String NOTES = "notes";
    private static final String METADATA = "metadata";
    private static final String PHONE_NUMBER = "phoneNumber";
    private static final String ERROR = "error";
    private static final String MESSAGE = "message";
    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json");

    public static String getAPIToken() {
        return System.getenv(TOKEN);
    }

    public static int getEventTypeId() {
        final String eventTypeId = System.getenv(EVENT_TYPE_ID);
        if (eventTypeId == null || eventTypeId.isBlank()) {
            throw new RuntimeException("The eventTypeId environment variable is not set.");
        }
        try {
            return Integer.parseInt(eventTypeId.trim());
        }
        catch (NumberFormatException event) {
            throw new RuntimeException("The eventTypeId environment variable must be a number.");
        }
    }

    @Override
    public HashMap<LocalDate, List<String[]>> getAppointmentMap(String doctorUsername, YearMonth selectedMonth) {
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
                final Appointment[] allAppointments= new Appointment[data.length()];
                for (int i = 0; i < data.length(); i++){
                    final JSONObject eachAppointment = data.getJSONObject(i);
                    LocalDateTime start = OffsetDateTime.parse(eachAppointment.getString(START))
                            .atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
                    LocalDateTime end = OffsetDateTime.parse(eachAppointment.getString(END))
                            .atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
                    final JSONObject patient = eachAppointment.getJSONArray(ATTENDEES).getJSONObject(0);
                    final Appointment appointment = new Appointment(
                            patient.getString(NAME),
                            doctorUsername,
                            start,
                            end,
                            patient.getString(EMAIL),
                            eachAppointment.optString(DESCRIPTION, ""));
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

    @Override
    public void save(Appointment appointment) {
        final OkHttpClient client = new OkHttpClient().newBuilder()
                .build();

        final JSONObject attendee = new JSONObject()
                .put(NAME, appointment.getPatientName())
                .put(EMAIL, appointment.getPatientEmail())
                .put(TIME_ZONE, ZoneId.systemDefault().getId());

        final JSONObject requestBody = new JSONObject()
                .put(START, appointment.getDateTime().atZone(ZoneId.systemDefault()).toInstant().toString())
                .put(EVENT_TYPE_ID, getEventTypeId())
                .put(ATTENDEE, attendee)
                .put(BOOKING_FIELDS_RESPONSES, new JSONObject().put(NOTES, appointment.getVisitReason()))
                .put(METADATA, new JSONObject().put(PHONE_NUMBER, appointment.getPhoneNumber()));

        final Request request = new Request.Builder()
                .url(API_URL)
                .post(RequestBody.create(requestBody.toString(), JSON_MEDIA_TYPE))
                .addHeader(AUTHORIZATION, getAPIToken())
                .addHeader(API_VERSION, API_VERSION_PARAMETER)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException(getErrorMessage(response));
            }
        }
        catch (IOException event) {
            throw new RuntimeException(event);
        }
    }

    private static String getErrorMessage(Response response) throws IOException {
        final String fallback = "Cal.com returned status " + response.code();
        final ResponseBody body = response.body();
        if (body == null) {
            return fallback;
        }
        try {
            final JSONObject json = new JSONObject(body.string());
            final JSONObject error = json.optJSONObject(ERROR);
            if (error != null && error.has(MESSAGE)) {
                return error.getString(MESSAGE);
            }
            return json.optString(MESSAGE, fallback);
        }
        catch (JSONException event) {
            return fallback;
        }
    }
}
