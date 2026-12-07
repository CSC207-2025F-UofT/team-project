package interface_adapter.job_grouping;

/** The job information displayed in the Job Grouping View. */
public class JobViewModelData {

    private final int id;
    private final String title;
    private final String company;
    private final String locations;

    /**
     * Creates the display data for a job.
     *
     * @param id the job identifier
     * @param title the job title
     * @param company the company name
     * @param locations the job locations
     */
    public JobViewModelData(
            int id, String title, String company, String locations) {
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