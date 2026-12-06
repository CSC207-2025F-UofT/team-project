package data_access;

import entities.CognitiveData;
import org.json.JSONObject;
import use_case.resercher_data_fetch.ResearcherDataFetchDataAccessInterface;
import use_case.researcher_graph_stats.ResearcherGraphDataAccessInterface;
import use_case.view_graph.ViewGraphDataAccessInterface;
import use_case.MemoryTest.CognitiveTestDataAccessInterface;
import use_case.add_mood.MoodDataAccessInterface;
import use_case.add_productivity.ProductivityDataAccessInterface;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap; // Keeping dates in order

/**
 * this class is for unit tests.
 * It keeps the data in a map instead of sending it to Supabase.
 *
 * Also has lots of comments cause I got confused lol T_T
 */
// It implements the same interfaces as the SupabaseCognitiveDataAccessObject class, so the interactors can use either one.
public class InMemoryDataAccessObject implements CognitiveTestDataAccessInterface,
        MoodDataAccessInterface, ProductivityDataAccessInterface, ViewGraphDataAccessInterface,
        ResearcherDataFetchDataAccessInterface, ResearcherGraphDataAccessInterface {

    /** username -> (date -> that day's data). TreeMap keeps the dates in order. */
    // A map inside a map: first find the user, then find the date.
    // e.g. "jerry" -> {2026-11-29 -> data, 2026-11-30 -> data}
    // A map cannot have the same key twice, so each user has at most one entry per date. This is like what we enforced in sql and also purnima's code
    private final Map<String, Map<LocalDate, CognitiveData>> data = new HashMap<>();

    @Override
    public List<CognitiveData> fetchAll() {
        final List<CognitiveData> result = new ArrayList<>();
        // data.values() gives each user's inner map (date -> data), without the usernames.
        for (Map<LocalDate, CognitiveData> userData : data.values()) {
            // userData.values() gives that user's entries, without the date keys. addAll adds them all to the list.
            // Dates are in order for each user, but not across all users.
            result.addAll(userData.values());
        }
        return result;
    }

    @Override
    public List<CognitiveData> fetchByUsername(String username) {
        // get(...) returns null if nothing is saved for this user.
        final Map<LocalDate, CognitiveData> userData = data.get(username);
        // condition ? a : b means "if the condition is true use a, otherwise use b".
        // So a user with no data gets an empty list instead of null.
        // new ArrayList<>(...) makes a copy, so changing the returned list does not change what is stored here.
        return userData == null ? new ArrayList<>() : new ArrayList<>(userData.values());
    }

    // The next three methods work the same way: copy the day's saved values, change one part, and store the result.
    @Override
    public void updateMood(String username, LocalDate date, String mood) {
        // Reading from the inside out:
        //   copyOf(...) = a builder holding what is already saved for that day
        //   .mood(mood) = replace only the mood
        //   .build()    = make the CognitiveData object
        //   put(...)    = store it
        put(username, copyOf(username, date).mood(mood).build());
    }

    @Override
    public void updateProductivity(String username, LocalDate date, Double productivity) {
        put(username, copyOf(username, date).productivityRating(productivity).build());
    }

    @Override
    public void saveUserAttemptTest(String username, boolean doneTest, String testType, double score) {
        if (doneTest) {
            put(username, copyOf(username, LocalDate.now()).cogTest(testType, score).build());
        }
    }

    /**
     * Starts a builder with the values already saved for this day, or the defaults if there are none.
     * copyOf and put together act like upsert in SupabaseCognitiveDataAccessObject.
     */
    private CognitiveData.CogBuilder copyOf(String username, LocalDate date) {
        // CognitiveData has no setters, so to change one value we build a new object from the old values.
        // A new builder starts with the defaults: mood "none", productivity 0.0, test type "blank", score 0.0.
        final CognitiveData.CogBuilder builder = new CognitiveData.CogBuilder(date);
        final Map<LocalDate, CognitiveData> userData = data.get(username);
        // Check userData for null first: calling .get(date) on null would throw a NullPointerException.
        final CognitiveData existing = userData == null ? null : userData.get(date);
        if (existing != null) {
            // Copy the saved values, so adding a mood does not erase the productivity or test score.
            builder.mood(existing.getMood())
                    .productivityRating(existing.getProductivityRating())
                    .cogTest(existing.getCogTestType(), existing.getCogTestResult());
        }
        return builder;
    }

    /** Creates or replaces the entry for this user and date. */
    private void put(String username, CognitiveData entry) {
        // computeIfAbsent returns the user's inner map.
        // key -> new TreeMap<>() is a lambda (a small function) that is only run when the map is missing.
        // The last .put(...) adds the entry, or replaces the old one if that date is already there.
        data.computeIfAbsent(username, key -> new TreeMap<>()).put(entry.getDate(), entry);
        // if new user, creates a TreeMap for the user, then adds the entry.

    }
}
