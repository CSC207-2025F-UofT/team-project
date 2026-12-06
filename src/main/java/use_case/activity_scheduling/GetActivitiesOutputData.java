package use_case.activity_scheduling;

import entity.Activity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GetActivitiesOutputData {

    private final List<Activity> activities;

    public GetActivitiesOutputData(List<Activity> activities) {
        this.activities = new ArrayList<>(activities);
    }

    public List<Activity> getActivities() {
        return Collections.unmodifiableList(activities);
    }
}
