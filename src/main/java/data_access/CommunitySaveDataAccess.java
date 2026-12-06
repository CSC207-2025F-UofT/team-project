package data_access;

import entity.CommunityPost;
import entity.Project;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.browse_community.BrowseCommunityDataAccessInterface;
import use_case.publish_project.PublishProjectDataAccessInterface;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for community project data backed by Supabase (Postgres REST API + Storage).
 */
public class CommunitySaveDataAccess
        implements PublishProjectDataAccessInterface, BrowseCommunityDataAccessInterface {

    private static final String SUPABASE_URL = System.getenv("SUPABASE_URL");
    private static final String SUPABASE_KEY = System.getenv("SUPABASE_KEY");
    private static final String TABLE_NAME = "posts";
    private static final String BUCKET_NAME = "project-image";

    // column names
    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_DESCRIPTION = "description";
    private static final String COL_CANVAS_URL = "canvas_url";
    private static final String COL_LIKES = "likes";
    private static final String COL_COMMENTS = "comments";
    private static final String COL_AUTHOR_ID = "author_id";
    private static final String COL_AUTHOR_NAME = "author_name";

    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json");
    private static final MediaType PNG_MEDIA_TYPE = MediaType.parse("image/png");

    private final OkHttpClient client = new OkHttpClient();
    private final ProjectImageRenderer imageRenderer = new ProjectImageRenderer();

    @Override
    public void addToCommunity(Project project, String projectId, String name,
                               String description, String userId, String displayName) {
        try {
            String imageUrl = uploadProjectImage(project, projectId);

            JSONObject row = new JSONObject();
            row.put(COL_ID, projectId);
            row.put(COL_NAME, nullToEmpty(name));
            row.put(COL_DESCRIPTION, nullToEmpty(description));
            row.put(COL_CANVAS_URL, imageUrl);
            row.put(COL_LIKES, "");
            row.put(COL_COMMENTS, "");
            row.put(COL_AUTHOR_ID, nullToEmpty(userId));
            row.put(COL_AUTHOR_NAME, nullToEmpty(displayName));

            RequestBody body = RequestBody.create(row.toString(), JSON_MEDIA_TYPE);
            Request request = baseRequest(SUPABASE_URL + "/rest/v1/" + TABLE_NAME)
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Prefer", "resolution=merge-duplicates")
                    .build();
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String err = response.body() != null ? response.body().string() : "";
                    throw new IOException("Image upload failed: " + response.code() + " " + err);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println(">>> addToCommunity called! URL=" + SUPABASE_URL + ", KEY=" + (SUPABASE_KEY != null));
    }

    @Override
    public void modifyInCommunity(Project project, String projectId, String name,
                                  String description, String userId, String displayName) {
        try {
            String canvasUrl = uploadProjectImage(project, projectId);

            JSONObject updates = new JSONObject();
            updates.put(COL_NAME, nullToEmpty(name));
            updates.put(COL_DESCRIPTION, nullToEmpty(description));
            updates.put(COL_CANVAS_URL, canvasUrl);
            updates.put(COL_AUTHOR_ID, nullToEmpty(userId));
            updates.put(COL_AUTHOR_NAME, nullToEmpty(displayName));

            patchRow(projectId, updates);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<CommunityPost> getPosts() {
        List<CommunityPost> posts = new ArrayList<>();
        Request request = baseRequest(SUPABASE_URL + "/rest/v1/" + TABLE_NAME + "?select=*")
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                return posts;
            }

            JSONArray array = new JSONArray(response.body().string());
            for (int i = 0; i < array.length(); i++) {
                JSONObject row = array.getJSONObject(i);

                String projectId = row.optString(COL_ID, "");
                String title = row.optString(COL_NAME, "");
                String description = row.optString(COL_DESCRIPTION, "");
                String canvasUrl = row.optString(COL_CANVAS_URL, "");
                List<String> likes = getListFromString(row.optString(COL_LIKES, ""));
                List<String> comments = getListFromString(row.optString(COL_COMMENTS, ""));
                String authorId = row.optString(COL_AUTHOR_ID, "");
                String authorName = row.optString(COL_AUTHOR_NAME, "");

                posts.add(new CommunityPost(
                        projectId, title, description, canvasUrl,
                        likes, comments, authorId, authorName
                ));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return posts;
    }

    @Override
    public List<String> getLikes(String projectId) {
        if (projectId == null || projectId.isBlank()) {
            return new ArrayList<>();
        }
        String rawLikes = fetchSingleColumn(projectId, COL_LIKES);
        return getListFromString(rawLikes);
    }

    @Override
    public void updateLikes(String id, List<String> likes) {
        if (id == null || id.isBlank()) {
            return;
        }

        String joinedLikes = "";
        if (likes != null && !likes.isEmpty()) {
            List<String> cleaned = new ArrayList<>();
            for (String likerId : likes) {
                if (likerId != null && !likerId.isBlank()) {
                    cleaned.add(likerId.trim().replace(";", ""));
                }
            }
            joinedLikes = String.join(";", cleaned);
        }

        JSONObject updates = new JSONObject();
        updates.put(COL_LIKES, joinedLikes);
        patchRow(id, updates);
    }

    @Override
    public List<String> getComments(String projectId) {
        if (projectId == null || projectId.isBlank()) {
            return new ArrayList<>();
        }
        String rawComments = fetchSingleColumn(projectId, COL_COMMENTS);
        return getListFromString(rawComments);
    }

    @Override
    public void updateComments(String id, List<String> comments) {
        if (id == null || id.isBlank()) {
            return;
        }

        String joinedComments = "";
        if (comments != null && !comments.isEmpty()) {
            List<String> cleaned = new ArrayList<>();
            for (String comment : comments) {
                if (comment != null) {
                    cleaned.add(comment.replace(";", ","));
                }
            }
            joinedComments = String.join(";", cleaned);
        }

        JSONObject updates = new JSONObject();
        updates.put(COL_COMMENTS, joinedComments);
        patchRow(id, updates);
    }

    private String uploadProjectImage(Project project, String projectId) throws IOException {
        BufferedImage outputImage = imageRenderer.render(project);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(outputImage, "png", baos);
        byte[] imageBytes = baos.toByteArray();

        String fileName = projectId + ".png";
        String uploadUrl = SUPABASE_URL + "/storage/v1/object/" + BUCKET_NAME + "/" + fileName;

        RequestBody body = RequestBody.create(imageBytes, PNG_MEDIA_TYPE);
        Request request = baseRequest(uploadUrl)
                .post(body)
                .addHeader("Content-Type", "image/png")
                .addHeader("x-upsert", "true")
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("uploading image went wrong");
            }
        }

        return SUPABASE_URL + "/storage/v1/object/public/" + BUCKET_NAME + "/" + fileName;
    }

    private void patchRow(String projectId, JSONObject updates) {
        String encodedId = URLEncoder.encode(projectId, StandardCharsets.UTF_8);
        String url = SUPABASE_URL + "/rest/v1/" + TABLE_NAME + "?" + COL_ID + "=eq." + encodedId;

        RequestBody body = RequestBody.create(updates.toString(), JSON_MEDIA_TYPE);
        Request request = baseRequest(url)
                .patch(body)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                System.err.println("patchRow went wrong");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String fetchSingleColumn(String projectId, String columnName) {
        String encodedId = URLEncoder.encode(projectId, StandardCharsets.UTF_8);
        String encodedCol = URLEncoder.encode(columnName, StandardCharsets.UTF_8);
        String url = SUPABASE_URL + "/rest/v1/" + TABLE_NAME
                + "?" + COL_ID + "=eq." + encodedId
                + "&select=" + encodedCol;

        Request request = baseRequest(url).get().build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                System.err.println("fetching column went wrong");
                return "";
            }
            JSONArray array = new JSONArray(response.body().string());
            if (!array.isEmpty()) {
                return array.getJSONObject(0).optString(columnName, "");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return "";
    }

    private Request.Builder baseRequest(String url) {
        return new Request.Builder()
                .url(url)
                .addHeader("apikey", SUPABASE_KEY);
    }

    private List<String> getListFromString(String raw) {
        List<String> items = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return items;
        }
        for (String item : raw.split(";")) {
            if (!item.isBlank()) {
                items.add(item.trim());
            }
        }
        return items;
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}