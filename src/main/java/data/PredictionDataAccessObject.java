package data;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.*;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

import entity.PredictionOption;
import use_case.create_prediction.CreatePredictionDataAccessInterface;
import com.google.api.core.ApiFuture;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import entity.Prediction;
import use_case.delete_prediction.DeletePredictionDataAccessInterface;
import use_case.fetch_predictions.FetchPredictionsDataAccessInterface;

/**
 * DAO for user data implemented using a File to persist the data.
 * this firestore genuinely testing my patience bro
 */
public class PredictionDataAccessObject implements CreatePredictionDataAccessInterface, FetchPredictionsDataAccessInterface, DeletePredictionDataAccessInterface {
    private static final String PREDICTIONS = "predictions";

    private final Firestore database;

    public PredictionDataAccessObject(Firestore database) { this.database = database; }


    public boolean existsByTitle(String title) {
        if (title == null || title.isBlank()){ throw new IllegalArgumentException("Title cannot be empty");}
        DocumentReference docRef = database.collection("predictions").document(title);
        ApiFuture<DocumentSnapshot> future = docRef.get();
        try{
            DocumentSnapshot document = future.get();
            return document.exists();
        } catch (Exception e){
            throw new RuntimeException("Database request failed: ", e);
        }
    }
    
    public void save(Prediction prediction){
        if (!isValidDocId(prediction.getTitle())) {
            throw new IllegalArgumentException("Prediction title contains characters not allowed in storage.");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("title", prediction.getTitle());
        data.put("description", prediction.getDescription());
        PredictionOption option1 = prediction.getOptions().get(0);
        PredictionOption option2 = prediction.getOptions().get(1);
        data.put("option1title",option1.getText());
        data.put("option2title",option2.getText());
        data.put("option1users",new ArrayList<String>().addAll(option1.getVoterIds()));
        data.put("option2users",new ArrayList<String>().addAll(option2.getVoterIds()));
        data.put("author", prediction.getAuthor());
        try {
            database.collection(PREDICTIONS).document(prediction.getTitle()).create(data).get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Could not save prediction", e);
        }
    }

    public List<Prediction> fetch(){
        List<Prediction> result = new ArrayList<>();

        try {
            QuerySnapshot collection = database.collection(PREDICTIONS).get().get();

            List<QueryDocumentSnapshot> documents = collection.getDocuments();

            for (QueryDocumentSnapshot doc : documents){
                PredictionOption option1 = new PredictionOption(doc.getString("option1title"));
                PredictionOption option2 = new PredictionOption(doc.getString("option2title"));
                List<String> option1users = new ArrayList<>();
                if (!(doc.get("option1users").equals(false))){
                    option1users = (List<String>) doc.get("option1users");
                }
                List<String> option2users = new ArrayList<>();
                if (!(doc.get("option2users").equals(false))){
                    option2users = (List<String>) doc.get("option2users");
                }
                for (String user : option1users){
                    option1.addVote(user);
                }
                for (String user : option2users){
                    option2.addVote(user);
                }
                List<PredictionOption> optionsList = new ArrayList<>();
                optionsList.add(option1);
                optionsList.add(option2);

                result.add(new Prediction(doc.getString("title"),
                        doc.getString("description"),
                        optionsList, doc.getString("author")));

            }

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Firestore lookup failed", e);
        }


        return result;
    }

    public boolean delete(String prediction){
        try {
            database.collection("predictions").document(prediction).delete();
        } catch (Exception e){
            throw new RuntimeException("Error deleting prediction: ", e);
        }
        if (existsByTitle(prediction)){
            return false;
        } else {
            return true;
        }


    }


    private static boolean isValidDocId(String id) {
        return id != null && !id.isEmpty() && !id.contains("/") && !id.equals(".") && !id.equals("..");
    }
}
