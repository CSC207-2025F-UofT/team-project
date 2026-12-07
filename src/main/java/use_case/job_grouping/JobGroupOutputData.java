package use_case.job_grouping;

import java.util.ArrayList;

/** The data required to display a job group. */
public class JobGroupOutputData {

    private final String name;
    private final ArrayList<JobOutputData> jobs;

    /**
     * Creates the data for a job group.
     *
     * @param name the name of the job group
     * @param jobs the jobs belonging to the group
     */
    public JobGroupOutputData(String name, ArrayList<JobOutputData> jobs) {
        this.name = name;
        this.jobs = new ArrayList<>(jobs);
    }

    public String getName() {
        return name;
    }

    public ArrayList<JobOutputData> getJobs() {
        return new ArrayList<>(jobs);
    }
}