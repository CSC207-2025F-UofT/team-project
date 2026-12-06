package use_case.activity_recommendation;

import entity.RecommendedActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GetRecommendationsOutputData {

    private final String destination;
    private final List<RecommendedActivity> recommendations;

    public GetRecommendationsOutputData(
            String destination,
            List<RecommendedActivity> recommendations) {

        this.destination = destination;

        this.recommendations =
                Collections.unmodifiableList(
                        new ArrayList<>(recommendations));
    }

    public String getDestination() {
        return destination;
    }

    public List<RecommendedActivity> getRecommendations() {
        return recommendations;
    }
}
