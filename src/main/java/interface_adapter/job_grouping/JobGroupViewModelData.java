package interface_adapter.job_grouping;

import java.util.ArrayList;

/** The job group information displayed in the Job Grouping View. */
public class JobGroupViewModelData {

    private final String name;
    private final ArrayList<JobViewModelData> jobs;

    /**
     * Creates the display data for a job group.
     *
     * @param name the name of the job group
     * @param jobs the jobs belonging to the group
     */
    public JobGroupViewModelData(
            String name, ArrayList<JobViewModelData> jobs) {
        this.name = name;
        this.jobs = new ArrayList<>(jobs);
    }

    public String getName() {
        return name;
    }

    public ArrayList<JobViewModelData> getJobs() {
        return new ArrayList<>(jobs);
    }
}