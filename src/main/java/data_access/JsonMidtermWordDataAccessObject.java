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

import use_case.midterm.MidtermWordDataAccessInterface;

/**
 * Reads the words for the Midterm from Hell from a JSON file in the
 * resources folder (midterm_words.json). The file looks like
 *   {"words": ["recursion", "syllabus", ...]}
 *
 * The file is read once, when this object is created. Because the words
 * live in a file, we can add or change them without touching any code.
 */
public class JsonMidtermWordDataAccessObject implements MidtermWordDataAccessInterface {

    private final List<String> words = new ArrayList<String>();

    /**
     * @param fileName the name of the JSON file in the resources folder,
     *                 e.g. "midterm_words.json"
     */
    public JsonMidtermWordDataAccessObject(String fileName) {
        JSONObject root = new JSONObject(readFile(fileName));
        JSONArray wordArray = root.getJSONArray("words");
        for (int i = 0; i < wordArray.length(); i++) {
            String word = wordArray.getString(i).trim();
            // Skip empty entries, and words that are already in the list.
            // The same word twice on one paper could never be answered twice.
            if (!word.isEmpty() && !alreadyHas(word)) {
                words.add(word);
            }
        }
    }

    @Override
    public List<String> getWords() {
        // Hand out a copy, so shuffling it does not shuffle our list.
        return new ArrayList<String>(words);
    }

    /** Capital letters are ignored, the same way they are when marking. */
    private boolean alreadyHas(String word) {
        for (int i = 0; i < words.size(); i++) {
            if (words.get(i).equalsIgnoreCase(word)) {
                return true;
            }
        }
        return false;
    }

    /** Reads the whole file into one String. */
    private String readFile(String fileName) {
        InputStream stream = getClass().getClassLoader().getResourceAsStream(fileName);
        if (stream == null) {
            throw new RuntimeException("Could not find the midterm word file: " + fileName);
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
            // The midterm cannot run without its words, so stop here with
            // a message that says which file was the problem.
            throw new RuntimeException("Could not read the midterm word file: " + fileName, ex);
        }
    }
}
