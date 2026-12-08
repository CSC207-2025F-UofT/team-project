package data_access;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import entity.IntroPage;
import use_case.view_intro.IntroDataAccessInterface;

/**
 * Reads the intro from a JSON file in the resources folder (intro.json).
 * The file looks like
 *   {"guideName": "Sam, your residence don",
 *    "pages": [{"title": "Welcome to UofT", "text": "Hey {name}! ..."}]}
 *
 * The file is read once, when this object is created. Because the words
 * live in a file, we can rewrite the intro without touching any code.
 */
public class JsonIntroDataAccessObject implements IntroDataAccessInterface {

    private final String guideName;
    private final List<IntroPage> pages = new ArrayList<IntroPage>();

    /**
     * @param fileName the name of the JSON file in the resources folder,
     *                 e.g. "intro.json"
     */
    public JsonIntroDataAccessObject(String fileName) {
        JSONObject root = new JSONObject(readFile(fileName));
        guideName = root.getString("guideName");

        JSONArray pageArray = root.getJSONArray("pages");
        for (int i = 0; i < pageArray.length(); i++) {
            JSONObject page = pageArray.getJSONObject(i);
            String text = page.getString("text").trim();
            // A page with nothing on it would only be an extra click.
            if (!text.isEmpty()) {
                pages.add(new IntroPage(page.getString("title").trim(), text));
            }
        }
        if (pages.isEmpty()) {
            throw new RuntimeException("The intro file has no pages to read: " + fileName);
        }
    }

    @Override
    public String getGuideName() {
        return guideName;
    }

    @Override
    public List<IntroPage> getPages() {
        // Hand out a copy, so nobody can change our list.
        return new ArrayList<IntroPage>(pages);
    }

    /** Reads the whole file into one String. */
    private String readFile(String fileName) {
        InputStream stream = getClass().getClassLoader().getResourceAsStream(fileName);
        if (stream == null) {
            throw new RuntimeException("Could not find the intro file: " + fileName);
        }
        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8));
            StringBuilder text = new StringBuilder();
            String line = reader.readLine();
            while (line != null) {
                text.append(line);
                text.append("\n");
                line = reader.readLine();
            }
            reader.close();
            return text.toString();
        } catch (IOException ex) {
            throw new RuntimeException("Could not read the intro file: " + fileName, ex);
        }
    }
}
