package data_access;

import entity.WeatherData;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import java.io.IOException;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.algorithm.AlgorithmDataAccessInterface;
import use_case.algorithm.WeatherDataAccessInterface;
import use_case.welcome.WelcomeWeatherDataAccessInterface;
import use_case.sign_up.LocationValidator;

public class OpenWeatherData implements WeatherDataAccessInterface, WelcomeWeatherDataAccessInterface, LocationValidator {
    private static final String API_KEY =
            System.getenv("OPENWEATHER_API_KEY");
    public static String[] weatherCall = {"https://api.openweathermap.org/data/2.5/weather?lat=",
            "&lon=", "&appid=", "&units=metric"};
    public static String[] geocodeCall = {"https://api.openweathermap.org/geo/1.0/zip?zip=",
            "&appid="};
    public boolean isValidCode;
    OkHttpClient client = new OkHttpClient();

    /**
     * Uses the Geocoding API to find a city's latitude and longitude, then calls
     * fetchWeatherByCoordinates using its values.
     *
     * @param zipCode     the zip code of the city with no spaces (e.g. M5S1A1)
     * @param countryCode the 2 letter standard country code of the city (e.g. CA)
     */
    public WeatherData getWeather(String zipCode, String countryCode) {
        final String cityInfo = zipCode + "," + countryCode;
        Request geoRequest = new Request.Builder()
                .url(geocodeCall[0] + cityInfo + geocodeCall[1] + API_KEY)
                .build();
        try (Response geoResponse = client.newCall(geoRequest).execute()) {
            if (geoResponse.isSuccessful()) {
                assert geoResponse.body() != null;

                String body = geoResponse.body().string();
                JSONObject city = new JSONObject(body);
                double lat = city.getDouble("lat");
                double lon = city.getDouble("lon");
                this.isValidCode = true;
                return fetchWeatherByCoordinates(lat, lon);

            } else if (geoResponse.code() == 404) {
                this.isValidCode = false;
                System.out.println("Invalid zip code or country code. Please try again!");
            } else {
                this.isValidCode = false;
                System.out.println("API Key failed.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Uses the OpenWeatherAPI to find the weather conditions of the city which holds
     * the latitude and longitude values from getWeather and turns the reply into
     * a WeatherData entity.
     *
     * @param lat latitude of city
     * @param lon longitude of city
     */
    public WeatherData fetchWeatherByCoordinates(double lat, double lon) {
        Request weatherRequest = new Request.Builder()
                .url(weatherCall[0] + lat + weatherCall[1] + lon + weatherCall[2] +
                        API_KEY + weatherCall[3])
                .build();
        try (Response weatherResponse = client.newCall(weatherRequest).execute()) {
            if (weatherResponse.isSuccessful()) {
                assert weatherResponse.body() != null;

                String body = weatherResponse.body().string();
                JSONObject city = new JSONObject(body);

                JSONArray weather = city.getJSONArray("weather");
                JSONObject condition = weather.getJSONObject(0);
                String cityCondition = condition.getString("main");

                JSONObject temperature = city.getJSONObject("main");
                double cityTemperature = temperature.getDouble("temp");
                return new WeatherData(cityTemperature, cityCondition);


            } else if (weatherResponse.code() == 404) {
                System.out.println("Invalid lat or lon, dev issue!");
            } else {
                System.out.println("API Key failed.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean IsValidCode(String zipCode, String countryCode) {
        this.isValidCode = false;
        getWeather(zipCode, countryCode);
        return this.isValidCode;
    }

//    public static void main(String[] args) {
//        OpenWeatherData weather = new OpenWeatherData();
//        System.out.println(weather.IsValidCode("M5S1A1", "ca"));
//        WeatherData today = weather.getWeather("M5S1A1", "CA");
//        System.out.println(today.getCondition());
//        System.out.println(today.getTemperature());
//        System.out.println(today.getWarmthLevels());
//        System.out.println(today.getAllConditions());
//
//    } this is just for me to quick test; uncomment if u want to check weather ;p
//    }
}
