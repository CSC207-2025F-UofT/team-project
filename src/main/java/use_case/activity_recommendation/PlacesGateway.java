package use_case.activity_recommendation;

import entity.RecommendedActivity;
import java.util.List;

public interface PlacesGateway {

    List<RecommendedActivity> searchActivities(
            String destination);

    default List<RecommendedActivity> searchActivities(
            String destination, String searchTerm) {
        return searchActivities(destination);
    }
}
