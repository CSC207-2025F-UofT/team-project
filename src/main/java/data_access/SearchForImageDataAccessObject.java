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


    public static String getAPIKey() {
        return System.getenv("access_key");
    }

    @Override
    public List<SearchImageResult> searchForImages(String query) {

        final OkHttpClient client = new OkHttpClient.Builder()
                .build();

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
                String imageUrl = urls.getString("small");
                String previewURL = urls.getString("thumb");

                JSONObject links = photo.getJSONObject("links");
                String downloadLocation = links.getString("download_location");

                JSONObject user = photo.getJSONObject("user");
                String photographerName = user.getString("name");
                String photographerProfileUrl = user.getJSONObject("links").getString("html");

                BufferedImage previewImage = ImageIO.read(new URL(previewURL));
                SearchImageResult image = new SearchImageResult(photoId, imageUrl, downloadLocation,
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
}
