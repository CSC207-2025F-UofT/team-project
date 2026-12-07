package entity;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JobGroupTest {

    private Job job(String title, String company, String url) {
        return new Job(title, new ArrayList<>(List.of("Java")), company, "2026-12-01",
                "desc", "Toronto, ON", "$100,000", url);
    }

    // ---------- Constructor and getters ----------

    @Test
    void constructorStoresNameAndJobs() {
        Job a = job("Dev", "Acme", "u1");
        Job b = job("Analyst", "Globex", "u2");

        JobGroup group = new JobGroup("Favourites", new ArrayList<>(List.of(a, b)));

        assertEquals("Favourites", group.getName());
        assertEquals(List.of(a, b), group.getJobs());
    }

    @Test
    void constructorWithEmptyListGivesEmptyGroup() {
        assertTrue(new JobGroup("Empty", new ArrayList<>()).getJobs().isEmpty());
    }

    @Test
    void constructorWithNullJobsThrows() {
        assertThrows(NullPointerException.class, () -> new JobGroup("Bad", null));
    }

    @Test
    void constructorAllowsNullName() {
        assertNull(new JobGroup(null, new ArrayList<>()).getName());
    }

    // ---------- Defensive copies ----------

    @Test
    void constructorCopiesInputList() {
        ArrayList<Job> input = new ArrayList<>();
        JobGroup group = new JobGroup("G", input);

        input.add(job("Dev", "Acme", "u"));

        assertTrue(group.getJobs().isEmpty());
    }

    @Test
    void getJobsReturnsCopy() {
        JobGroup group = new JobGroup("G", new ArrayList<>(List.of(job("Dev", "Acme", "u"))));

        group.getJobs().clear();

        assertEquals(1, group.getJobs().size());
    }

    @Test
    void getJobsReturnsNewListEachCall() {
        JobGroup group = new JobGroup("G", new ArrayList<>());

        assertNotSame(group.getJobs(), group.getJobs());
    }

    // ---------- addJob ----------

    @Test
    void addJobAppendsJob() {
        JobGroup group = new JobGroup("G", new ArrayList<>());
        Job a = job("Dev", "Acme", "u1");
        Job b = job("Analyst", "Globex", "u2");

        group.addJob(a);
        group.addJob(b);

        assertEquals(List.of(a, b), group.getJobs());
    }

    @Test
    void addJobSkipsSameInstanceTwice() {
        JobGroup group = new JobGroup("G", new ArrayList<>());
        Job a = job("Dev", "Acme", "u");

        group.addJob(a);
        group.addJob(a);

        assertEquals(1, group.getJobs().size());
    }

    @Test
    void addJobSkipsEquivalentJobWithDifferentId() {
        // Job.equals compares title, company and url, not id
        JobGroup group = new JobGroup("G", new ArrayList<>());
        Job first = job("Dev", "Acme", "u");
        Job duplicate = job("Dev", "Acme", "u");

        group.addJob(first);
        group.addJob(duplicate);

        assertEquals(1, group.getJobs().size());
        assertSame(first, group.getJobs().get(0));
    }

    @Test
    void addJobAcceptsJobsThatDifferInIdentityFields() {
        JobGroup group = new JobGroup("G", new ArrayList<>());

        group.addJob(job("Dev", "Acme", "u"));
        group.addJob(job("Dev", "Globex", "u"));
        group.addJob(job("Dev", "Acme", "u2"));

        assertEquals(3, group.getJobs().size());
    }

    @Test
    void constructorDoesNotDeduplicateInitialJobs() {
        // Only addJob dedupes; the constructor copies the list as-is.
        Job a = job("Dev", "Acme", "u");
        Job b = job("Dev", "Acme", "u");

        JobGroup group = new JobGroup("G", new ArrayList<>(List.of(a, b)));

        assertEquals(2, group.getJobs().size());
    }

    // ---------- toString ----------

    @Test
    void toStringForEmptyGroup() {
        assertEquals("JobGroup{name=Empty, jobs=[]}",
                new JobGroup("Empty", new ArrayList<>()).toString());
    }

    @Test
    void toStringIncludesNameAndJobsSection() {
        JobGroup group = new JobGroup("Favourites", new ArrayList<>(List.of(job("Dev", "Acme", "u"))));

        String text = group.toString();

        assertTrue(text.startsWith("JobGroup{name=Favourites, jobs=["));
        assertTrue(text.endsWith("]}"));
    }
}