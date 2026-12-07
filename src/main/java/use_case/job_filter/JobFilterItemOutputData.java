package use_case.job_filter;

/** A matching job returned by the filter use case. */
public record JobFilterItemOutputData(
    int id, String title, String company, String locations, String date, String salary) {}
