package data_access;

import entity.Appointment;
import okhttp3.*;
import use_case.book_appointment.BookAppointmentDataAccessInterface;
import use_case.doctor_calendar.ViewDoctorCalendarDataAccessInterface;
import use_case.view_times.ViewTimesDataAccessInterface;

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
        BookAppointmentDataAccessInterface, ViewTimesDataAccessInterface {
    private static final String API_URL = "https://api.cal.com/v2/bookings";
    private static final String SLOTS_URL = "https://api.cal.com/v2/slots";
    private static final String SLOTS_API_VERSION_PARAMETER = "2024-09-04";
    private static final String LIMIT = "limit";
    private static final String LIMIT_PARAMETER = "100";
    private static final String AUTHORIZATION = "Authorization";
    private static final String TOKEN = "token";
    private static final String API_VERSION = "cal-api-version";
    private static final String API_VERSION_PARAMETER = "2026-05-01";
    private static final String DATA = "data";
    private static final String NAME = "name";
    private static final String EMAIL = "email";
    private static final String PHONE_NUMBER = "phoneNumber";
    private static final String VISIT_REASON = "visitReason";
    private static final String ATTENDEES = "attendees";
    private static final String START = "start";
    private static final String END = "end";
    private static final String DOCTOR_USERNAME = "doctorUsername";
    private static final String EVENT_TYPE_ID = "eventTypeId";
    private static final int APPOINTMENT_EVENT_TYPE_ID = 8055277;
    private static final String ATTENDEE = "attendee";
    private static final String TIME_ZONE = "timeZone";
    private static final String BOOKING_FIELDS_RESPONSES = "bookingFieldsResponses";
    private static final String NOTES = "notes";
    private static final String ERROR = "error";
    private static final String MESSAGE = "message";
    private static final String METADATA = "metadata";
    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json");
    private static final String STATUS = "status";
    private static final String SUCCESS = "success";

    public static String getAPIToken() {
        return System.getenv(TOKEN);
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
            if (response.isSuccessful() && SUCCESS.equals(responseBody.optString(STATUS))) {
                final JSONArray data = responseBody.getJSONArray(DATA);
                final List<Appointment> allAppointments= new ArrayList<>();
                for (int i = 0; i < data.length(); i++){
                    final JSONObject eachAppointment = data.getJSONObject(i);
                    final JSONObject metadata = eachAppointment.getJSONObject(METADATA);
                    if (!Objects.equals(metadata.optString(DOCTOR_USERNAME), doctorUsername)) {
                        continue;
                    }
                    LocalDateTime start = OffsetDateTime.parse(eachAppointment.getString(START))
                            .atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
                    LocalDateTime end = start.plusMinutes(15);
                    final JSONObject patient = eachAppointment.getJSONArray(ATTENDEES).getJSONObject(0);
                    final Appointment appointment = new Appointment(
                            patient.getString(NAME),
                            metadata.getString(DOCTOR_USERNAME),
                            start,
                            end,
                            patient.getString(EMAIL),
                            metadata.getString(VISIT_REASON),
                            patient.getString(PHONE_NUMBER));
                    allAppointments.add(appointment);
                }

                allAppointments.sort(Comparator.comparing(Appointment::getStartTime));

                HashMap<LocalDate, List<String[]>> appointmentMap = new HashMap<>();
                for (Appointment appointment : allAppointments ){
                    LocalDate startDate =appointment.getStartTime().toLocalDate();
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

            if (response.isSuccessful() && SUCCESS.equals(responseBody.optString(STATUS))) {
                final JSONArray data = responseBody.getJSONArray(DATA);
                for (int i = 0; i < data.length(); i++) {
                    final JSONObject eachAppointment = data.getJSONObject(i);
                    final JSONObject metadata = eachAppointment.getJSONObject(METADATA);
                    if (Objects.equals(metadata.optString(DOCTOR_USERNAME), doctorUsername)) {
                        return true;
                    }
                }
                return false;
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
                .put(PHONE_NUMBER, appointment.getPhoneNumber())
                .put(TIME_ZONE, ZoneId.systemDefault().getId());

        final JSONObject metadata = new JSONObject()
                .put(VISIT_REASON, appointment.getVisitReason())
                .put(DOCTOR_USERNAME,appointment.getDoctorUsername());

        final JSONObject requestBody = new JSONObject()
                .put(START, appointment.getStartTime().atZone(ZoneId.systemDefault()).toInstant().toString())
                .put(EVENT_TYPE_ID, APPOINTMENT_EVENT_TYPE_ID)
                .put(ATTENDEE, attendee)
                .put(METADATA, metadata);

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

    @Override
    public LocalDateTime[] getTimes(LocalDate date) {
        final OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        final ZoneId zone = ZoneId.systemDefault();

        // Ask for the whole local day; Cal.com takes the range as UTC instants
        final HttpUrl url = Objects.requireNonNull(HttpUrl.parse(SLOTS_URL)).newBuilder()
                .addQueryParameter(EVENT_TYPE_ID, String.valueOf(APPOINTMENT_EVENT_TYPE_ID))
                .addQueryParameter(START, date.atStartOfDay(zone).toInstant().toString())
                .addQueryParameter(END, date.plusDays(1).atStartOfDay(zone).toInstant().toString())
                .addQueryParameter(TIME_ZONE, zone.getId())
                .build();
        final Request request = new Request.Builder()
                .url(url)
                .addHeader(AUTHORIZATION, getAPIToken())
                .addHeader(API_VERSION, SLOTS_API_VERSION_PARAMETER)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException(getErrorMessage(response));
            }
            // Reply: {"status": "success", "data": {"2026-12-08": [{"start": "2026-12-08T09:00:00.000-05:00"}, ...]}}
            final JSONObject data = new JSONObject(response.body().string()).getJSONObject(DATA);
            final LocalDateTime now = LocalDateTime.now();
            final List<LocalDateTime> times = new ArrayList<>();

            for (String day : data.keySet()) {
                final JSONArray slots = data.getJSONArray(day);
                for (int i = 0; i < slots.length(); i++) {
                    final Object slot = slots.get(i);
                    final String start = slot instanceof JSONObject
                            ? ((JSONObject) slot).getString(START) : slot.toString();
                    final LocalDateTime time = OffsetDateTime.parse(start)
                            .atZoneSameInstant(zone).toLocalDateTime();
                    if (time.toLocalDate().equals(date) && time.isAfter(now)) {
                        times.add(time);
                    }
                }
            }
            Collections.sort(times);
            return times.toArray(new LocalDateTime[0]);
        }
        catch (IOException | JSONException event) {
            throw new RuntimeException(event);
        }
    }
}
