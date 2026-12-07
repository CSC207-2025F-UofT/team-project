package entity;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JobTest {

    private Job job(String title, String company, String url) {
        return new Job(
                title,
                new ArrayList<>(List.of("Java", "SQL")),
                company,
                "2026-12-01",
                "Some description",
                "Toronto, ON",
                "$100,000",
                url);
    }

    // ---------- Constructor and getters ----------

    @Test
    void gettersReturnConstructorValues() {
        ArrayList<String> skills = new ArrayList<>(List.of("Java", "SQL"));

        Job job =
                new Job(
                        "Backend Developer",
                        skills,
                        "Acme",
                        "2026-12-01",
                        "Build APIs",
                        "Toronto, ON",
                        "$100,000",
                        "https://example.com/job/1");

        assertEquals("Backend Developer", job.getTitle());
        assertEquals(List.of("Java", "SQL"), job.getSkillsNeeded());
        assertEquals("Acme", job.getCompany());
        assertEquals("2026-12-01", job.getDate());
        assertEquals("Build APIs", job.getDescription());
        assertEquals("Toronto, ON", job.getLocations());
        assertEquals("$100,000", job.getSalary());
        assertEquals("https://example.com/job/1", job.getUrl());
    }

    @Test
    void getSkillsNeededReturnsTheSameListInstance() {
        ArrayList<String> skills = new ArrayList<>(List.of("Java"));

        Job job = new Job("T", skills, "C", "d", "desc", "loc", "sal", "url");

        assertSame(skills, job.getSkillsNeeded());
    }

    @Test
    void acceptsNullFieldsWithoutThrowing() {
        assertDoesNotThrow(() -> new Job(null, null, null, null, null, null, null, null));
    }

    // ---------- ID assignment ----------

    @Test
    void idsAreAssignedSequentially() {
        // currentID is static, so compare relative to each other rather than to a fixed number
        Job first = job("A", "Acme", "u1");
        Job second = job("B", "Acme", "u2");
        Job third = job("C", "Acme", "u3");

        assertEquals(first.getId() + 1, second.getId());
        assertEquals(second.getId() + 1, third.getId());
    }

    @Test
    void idsAreUniqueEvenForIdenticalJobs() {
        Job first = job("Same", "Acme", "u");
        Job second = job("Same", "Acme", "u");

        assertNotEquals(first.getId(), second.getId());
    }

    // ---------- equals ----------

    @Test
    void equalsIsReflexive() {
        Job job = job("Dev", "Acme", "u");

        assertEquals(job, job);
    }

    @Test
    void jobsWithSameTitleCompanyAndUrlAreEqual() {
        Job first = job("Dev", "Acme", "https://example.com/1");
        Job second = job("Dev", "Acme", "https://example.com/1");

        assertEquals(first, second);
        assertEquals(second, first); // symmetric
    }

    @Test
    void equalsIgnoresIdAndNonIdentityFields() {
        Job first =
                new Job("Dev", new ArrayList<>(List.of("Java")), "Acme", "2026-01-01",
                        "desc A", "Toronto", "$90k", "https://example.com/1");
        Job second =
                new Job("Dev", new ArrayList<>(List.of("Python")), "Acme", "2026-12-31",
                        "desc B", "Vancouver", "$150k", "https://example.com/1");

        assertNotEquals(first.getId(), second.getId());
        assertEquals(first, second);
    }

    @Test
    void jobsWithDifferentTitleAreNotEqual() {
        assertNotEquals(job("Dev", "Acme", "u"), job("Analyst", "Acme", "u"));
    }

    @Test
    void jobsWithDifferentCompanyAreNotEqual() {
        assertNotEquals(job("Dev", "Acme", "u"), job("Dev", "Globex", "u"));
    }

    @Test
    void jobsWithDifferentUrlAreNotEqual() {
        assertNotEquals(job("Dev", "Acme", "u1"), job("Dev", "Acme", "u2"));
    }

    @Test
    void jobIsNotEqualToNull() {
        assertNotEquals(null, job("Dev", "Acme", "u"));
    }

    @Test
    void jobIsNotEqualToDifferentType() {
        assertNotEquals("Dev", job("Dev", "Acme", "u"));
    }

    @Test
    void equalsHandlesNullIdentityFields() {
        Job first = job(null, null, null);
        Job second = job(null, null, null);
        Job withTitle = job("Dev", null, null);

        assertEquals(first, second);
        assertNotEquals(first, withTitle);
        assertNotEquals(withTitle, first);
    }

    // ---------- hashCode ----------

    @Test
    void equalJobsHaveEqualHashCodes() {
        Job first = job("Dev", "Acme", "u");
        Job second = job("Dev", "Acme", "u");

        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void hashCodeIsStableAcrossCalls() {
        Job job = job("Dev", "Acme", "u");

        assertEquals(job.hashCode(), job.hashCode());
    }

    @Test
    void hashCodeDoesNotThrowWithNullFields() {
        assertDoesNotThrow(() -> job(null, null, null).hashCode());
    }

    @Test
    void equalJobsCollapseInAHashSet() {
        java.util.Set<Job> set = new java.util.HashSet<>();
        set.add(job("Dev", "Acme", "u"));
        set.add(job("Dev", "Acme", "u"));
        set.add(job("Analyst", "Acme", "u"));

        assertEquals(2, set.size());
    }
}