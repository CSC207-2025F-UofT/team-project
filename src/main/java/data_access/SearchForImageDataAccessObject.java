package data_access;

import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;


import use_case.search_for_image.SearchForImageDataAccessInterface;
import use_case.search_for_image.SearchImageResult;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SearchForImageDataAccessObject implements SearchForImageDataAccessInterface {

    private static final String API_URL = "https://api.unsplash.com/";
    final OkHttpClient client = new OkHttpClient.Builder().build();


    public static String getAPIKey() {
        return System.getenv("access_key");
    }

    @Override
    public List<SearchImageResult> searchForImages(String query) {

        final HttpUrl url = Objects.requireNonNull(
                        HttpUrl.parse(API_URL + "/search/photos"))
                .newBuilder()
                .addQueryParameter("query", query)
                .addQueryParameter("per_page", "10")
                .addQueryParameter("content_filter", "high")
                .build();

        final Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Client-ID " + getAPIKey())
                .build();

        try {
            final Response response = client.newCall(request).execute();

            if (!response.isSuccessful()) {
                throw new RuntimeException("Image search failed. HTTP status: " + response.code());
            }

            final JSONObject responseBody = new JSONObject(response.body().string());
            final JSONArray results = responseBody.getJSONArray("results");

            List<SearchImageResult> images = new ArrayList<>();

            for (int i = 0; i < results.length(); i++) {
                JSONObject photo = results.getJSONObject(i);

                String photoId = photo.getString("id");

                JSONObject urls = photo.getJSONObject("urls");
                String previewURL = urls.getString("thumb");

                JSONObject user = photo.getJSONObject("user");
                String photographerName = user.getString("name");
                String photographerProfileUrl = user.getJSONObject("links").getString("html");

                BufferedImage previewImage = ImageIO.read(new URL(previewURL));
                SearchImageResult image = new SearchImageResult(photoId,
                                                                photographerName, photographerProfileUrl,
                                                                previewImage);

                images.add(image);
            }

            return images;
        }
        catch (IOException exception) {
            throw new RuntimeException("Unable to connect to Unsplash.", exception);
        }
        catch (JSONException exception) {
            throw new RuntimeException("Unable to process the image search results returned by Unsplash.", exception);
        }
    }

    @Override
    public String[] getPhotoDetails(String photoId) {
        String url = API_URL + "/photos/" + photoId;

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Client-ID " + getAPIKey())
                .build();

        try (Response response = client.newCall(request).execute()) {

            if (!response.isSuccessful() || response.body() == null) {
                throw new RuntimeException("Unable to retrieve photo details.");
            }

            JSONObject json = new JSONObject(response.body().string());

            String imageUrl = json.getJSONObject("urls")
                    .getString("regular");

            String downloadLocation = json.getJSONObject("links")
                    .getString("download_location");

            return new String[]{imageUrl, downloadLocation};

        } catch (IOException e) {
            throw new RuntimeException("Unable to connect to Unsplash.", e);
        }
    }

    @Override
    public void trackDownload(String downloadLocation) {
        Request request = new Request.Builder()
                .url(downloadLocation)
                .addHeader("Authorization", "Client-ID " + getAPIKey())
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException("Unable to track image download.");
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to track image download.", e);
        }
    }

    @Override
    public BufferedImage downloadImage(String imageUrl) {
        try {
            return ImageIO.read(new URL(imageUrl));
        } catch (IOException e) {
            throw new RuntimeException("Unable to download image.", e);
        }
    }
}
