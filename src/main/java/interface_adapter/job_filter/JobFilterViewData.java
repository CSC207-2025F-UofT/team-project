package interface_adapter.job_filter;

/** A job displayed in the filter results and selectable by ID. */
public record JobFilterViewData(
    int id, String title, String company, String locations, String date, String salary) {}
