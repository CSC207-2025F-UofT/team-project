package interface_adapter.add_to_shortlist;

import entity.JobPosting;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the search result posting lookup.
 */
class SearchResultPostingLookupTest {

  private JobPosting createPosting(String id, String title) {
    return new JobPosting.Builder("greenhouse", "example", id)
        .title(title)
        .company("Example Company")
        .applicationUrl("https://example.com/jobs/" + id)
        .build();
  }

  @Test
  void testFindPostingById() {
    SearchResultPostingLookup lookup = new SearchResultPostingLookup();
    JobPosting posting = createPosting("101", "Software Intern");

    lookup.replaceResults(List.of(posting));

    Assertions.assertSame(
        posting, lookup.findById(posting.getStableId()).orElseThrow());
  }

  @Test
  void testReplaceResults() {
    SearchResultPostingLookup lookup = new SearchResultPostingLookup();
    JobPosting first = createPosting("101", "Software Intern");
    JobPosting second = createPosting("102", "Data Intern");

    lookup.replaceResults(List.of(first));
    lookup.replaceResults(List.of(second));

    Assertions.assertTrue(
        lookup.findById(first.getStableId()).isEmpty());
    Assertions.assertSame(
        second, lookup.findById(second.getStableId()).orElseThrow());
  }

  @Test
  void testMissingPosting() {
    SearchResultPostingLookup lookup = new SearchResultPostingLookup();

    Assertions.assertTrue(lookup.findById("unknown").isEmpty());
    Assertions.assertTrue(lookup.findById(null).isEmpty());
  }

  @Test
  void testDuplicateStableIds() {
    SearchResultPostingLookup lookup = new SearchResultPostingLookup();
    JobPosting first = createPosting("101", "Software Intern");
    JobPosting duplicate = createPosting("101", "Updated Title");

    lookup.replaceResults(List.of(first, duplicate));

    Assertions.assertSame(
        first, lookup.findById(first.getStableId()).orElseThrow());
  }
}
