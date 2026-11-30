package use_case.view_shortlist;

import entity.JobPosting;
import java.util.List;

/** Read operations required to view a user's shortlist. */
public interface ViewShortlistDataAccessInterface {
  /** Returns the saved postings for the given user, including an empty list. */
  List<JobPosting> getSavedPostings(String userId);
}