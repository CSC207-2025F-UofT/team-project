package data_access;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import entity.Library;
import entity.QuizResult;
import use_case.QuizResultData;
import use_case.find_matches.FindMatchesDataAccessInterface;
import use_case.save_result.SaveResultDataAccessInterface;
import use_case.view_history.ViewHistoryDataAccessInterface;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * Saves and loads quiz results in Firebase Firestore (collection "quizResults").
 */
public class FirestoreQuizResultDAO implements SaveResultDataAccessInterface,
        ViewHistoryDataAccessInterface, FindMatchesDataAccessInterface {
    private static final String COLLECTION = "quizResults";
    private final Firestore db;

    // Set up Firestore DB with JSON key
    public FirestoreQuizResultDAO(String serviceAccountPath) throws IOException {
        try (FileInputStream key = new FileInputStream(serviceAccountPath)) {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(key))
                    .build();
            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
            }
        }
        this.db = FirestoreClient.getFirestore();
    }

    // Save name, result in a DB row
    @Override
    public void save(QuizResultData result) {
        Map<String, Object> doc = new HashMap<>();
        doc.put("userName", result.userName());
        doc.put("dateTaken", result.dateTaken().toString());
        doc.put("chosenIndices", result.chosenIndices());
        doc.put("matchedLibrary", result.libraryId());
        try {
            db.collection(COLLECTION).add(doc).get();
        } catch (InterruptedException | ExecutionException e) {
            // For example when your wifi dies
            throw new RuntimeException("Could not save result to Firestore", e);
        }
    }

    // Retrieve QuizResult by username
    @Override
    public List<QuizResult> findByUserName(String userName) {
        try {
            List<QueryDocumentSnapshot> docs = db.collection(COLLECTION)
                    .whereEqualTo("userName", userName)
                    .get().get().getDocuments();
            List<QuizResult> results = new ArrayList<>();
            for (QueryDocumentSnapshot doc : docs) {
                results.add(toEntity(doc));
            }
            return results;
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Could not load results from Firestore", e);
        }
    }

    @Override
    public List<QuizResultData> findByLibrary(String libraryId) {
        try {
            List<QueryDocumentSnapshot> docs = db.collection(COLLECTION)
                    .whereEqualTo("matchedLibrary", libraryId)
                    .get().get().getDocuments();

            List<QuizResultData> results = new ArrayList<>();

            for (QueryDocumentSnapshot doc : docs) {
                results.add(toResultData(doc));
            }

            return results;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Could not load matching results", e);
        } catch (ExecutionException e) {
            throw new RuntimeException("Could not load matching results", e);
        }
    }
    private QuizResult toEntity(DocumentSnapshot doc) {
        QuizResultData result = toResultData(doc);
        return new QuizResult(result.userName(), result.dateTaken(), result.chosenIndices(),
                Library.valueOf(result.libraryId()));
    }

    @SuppressWarnings("unchecked")
    private QuizResultData toResultData(DocumentSnapshot doc) {
        List<Long> raw = (List<Long>) doc.get("chosenIndices"); // Firestore stores numbers as Long
        List<Integer> chosenIndices = new ArrayList<>();
        for (Long n : raw) {
            chosenIndices.add(n.intValue());
        }
        return new QuizResultData(
                doc.getString("userName"),
                LocalDate.parse(doc.getString("dateTaken")),
                chosenIndices,
                doc.getString("matchedLibrary"));
    }
}
