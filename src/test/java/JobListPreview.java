import interface_adapter.job_list.JobListState;
import interface_adapter.job_list.JobListViewModel;
import java.util.ArrayList;
import java.util.Arrays;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import view.JobListView;

/** Standalone preview for the JobList view with sample job listings. */
public final class JobListPreview {

  private JobListPreview() {}

  /** Opens the preview window. */
  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      final JobListViewModel viewModel = new JobListViewModel();
      final JobListState state = viewModel.getState();
      fillSampleJobs(state);
      viewModel.notifyStateChanged();

      final JFrame frame = new JFrame("Job List Preview");
      frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
      frame.setContentPane(new JobListView(viewModel));
      frame.setSize(1100, 700);
      frame.setLocationRelativeTo(null);
      frame.setVisible(true);
    });
  }

  private static void fillSampleJobs(JobListState state) {
    state.setTitles(
        new ArrayList<>(
            Arrays.asList(
                "Software Engineer Intern", "Junior Data Analyst", "Frontend Developer Co-op")));
    state.setCompanies(
        new ArrayList<>(
            Arrays.asList("Northstar Technologies", "Maple Leaf Analytics", "Brightside Labs")));
    state.setLocations(
        new ArrayList<>(
            Arrays.asList("Toronto, ON · Hybrid", "Toronto, ON · On-site", "Remote · Canada")));
    state.setDates(
        new ArrayList<>(
            Arrays.asList("Posted recently", "Posted recently", "Posted recently")));
    state.setSalaries(
        new ArrayList<>(
            Arrays.asList("$28-$35 per hour", "$60,000-$75,000 per year", "$25-$32 per hour")));
    state.setSkills(
        new ArrayList<>(
            Arrays.asList(
                new ArrayList<>(Arrays.asList("Java", "Git", "Data Structures")),
                new ArrayList<>(Arrays.asList("SQL", "Python", "Data Visualization")),
                new ArrayList<>(Arrays.asList("JavaScript", "React", "CSS")))));
    state.setDescriptions(
        new ArrayList<>(
            Arrays.asList(
                "Work with a product engineering team to build and test features. This internship "
                    + "includes mentorship, code reviews, and opportunities to contribute to "
                    + "production projects.",
                "Help analyze datasets, prepare reports, and communicate insights to "
                    + "cross-functional teams. Experience with SQL and Python is an asset.",
                "Build accessible user interfaces and collaborate with designers and backend "
                    + "developers in an agile environment.")));
    state.setUrls(
        new ArrayList<>(
            Arrays.asList(
                "https://example.com/jobs/software-engineer-intern",
                "https://example.com/jobs/junior-data-analyst",
                "https://example.com/jobs/frontend-developer-coop")));
  }
}
