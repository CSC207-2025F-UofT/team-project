package interface_adapter.view_shortlist;

import java.util.List;

/** Immutable presentation state for the View Shortlist use case. */
public final class ViewShortlistState {

  private final List<Row> rows;
  private final String message;
  private final boolean loading;
  private final boolean error;

  /** Constructs a shortlist presentation state. */
  public ViewShortlistState(
      List<Row> rows, String message, boolean loading, boolean error) {
    this.rows = List.copyOf(rows);
    this.message = message;
    this.loading = loading;
    this.error = error;
  }

  public List<Row> getRows() {
    return rows;
  }

  public String getMessage() {
    return message;
  }

  public boolean isLoading() {
    return loading;
  }

  public boolean isError() {
    return error;
  }

  /** Immutable display information for one saved internship posting. */
  public static final class Row {

    private final String id;
    private final String title;
    private final String company;
    private final String location;
    private final String applicationUrl;

    /** Constructs a display row for a saved internship posting. */
    public Row(
        String id, String title, String company, String location, String applicationUrl) {
      this.id = id;
      this.title = title;
      this.company = company;
      this.location = location;
      this.applicationUrl = applicationUrl;
    }

    public String getId() {
      return id;
    }

    public String getTitle() {
      return title;
    }

    public String getCompany() {
      return company;
    }

    public String getLocation() {
      return location;
    }

    public String getApplicationUrl() {
      return applicationUrl;
    }
  }
}