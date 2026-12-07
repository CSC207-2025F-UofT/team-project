package entity;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JobFactoryTest {

    private final JobFactory factory = new JobFactory();

    @Test
    void createReturnsJobWithAllFieldsPassedThrough() {
        ArrayList<String> skills = new ArrayList<>(List.of("Java", "SQL"));

        Job job =
                factory.create(
                        "Backend Developer",
                        skills,
                        "Acme",
                        "2026-12-01",
                        "Build APIs",
                        "Toronto, ON",
                        "$100,000",
                        "https://example.com/job/1");

        assertNotNull(job);
        assertEquals("Backend Developer", job.getTitle());
        assertSame(skills, job.getSkillsNeeded());
        assertEquals("Acme", job.getCompany());
        assertEquals("2026-12-01", job.getDate());
        assertEquals("Build APIs", job.getDescription());
        assertEquals("Toronto, ON", job.getLocations());
        assertEquals("$100,000", job.getSalary());
        assertEquals("https://example.com/job/1", job.getUrl());
    }

    @Test
    void eachCallCreatesANewJobWithAFreshId() {
        Job first = factory.create("Dev", new ArrayList<>(), "Acme", "d", "desc", "loc", "sal", "u");
        Job second = factory.create("Dev", new ArrayList<>(), "Acme", "d", "desc", "loc", "sal", "u");

        assertNotSame(first, second);
        assertNotEquals(first.getId(), second.getId());
        assertEquals(first, second); // same posting by Job.equals
    }

    @Test
    void createAcceptsEmptySkillsList() {
        Job job = factory.create("Dev", new ArrayList<>(), "Acme", "d", "desc", "loc", "sal", "u");

        assertTrue(job.getSkillsNeeded().isEmpty());
    }
}