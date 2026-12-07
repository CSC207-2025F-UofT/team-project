package interface_adapter.dashboard;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formats dates the same way on every dashboard card, e.g. "Nov 24". */
public final class DashboardDates {

  private static final DateTimeFormatter SHORT_DATE =
      DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);

  private DashboardDates() {
  }

  /** Formats a date and time in the short form shown on dashboard cards. */
  public static String shortDate(LocalDateTime dateTime) {
    return SHORT_DATE.format(dateTime);
  }
}
