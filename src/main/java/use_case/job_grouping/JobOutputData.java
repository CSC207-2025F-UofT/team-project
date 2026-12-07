package use_case.job_grouping;

/** The data required to display a job. */
public class JobOutputData {

    private final int id;
    private final String title;
    private final String company;
    private final String locations;

    /**
     * Creates the data for a job.
     *
     * @param id the job ID
     * @param title the job title
     * @param company the company offering the job
     * @param locations the job locations
     */
    public JobOutputData(int id, String title, String company, String locations) {
        this.id = id;
        this.title = title;
        this.company = company;
        this.locations = locations;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCompany() {
        return company;
    }

    public String getLocations() {
        return locations;
    }
}