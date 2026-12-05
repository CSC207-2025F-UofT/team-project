package entity;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StudentTest {

    private Job job(String title) {
        return new Job(title, new ArrayList<>(List.of("Java")), "Acme", "2026-12-01",
                "desc", "Toronto, ON", "$100,000", "https://example.com/" + title);
    }

    private JobGroup group(String name) {
        return new JobGroup(name, new ArrayList<>());
    }

    // ---------- Constructors ----------

    @Test
    void fullConstructorStoresAllFields() {
        JobGroup favourites = group("Favourites");

        Student student = new Student(
                "alice", "pw",
                new ArrayList<>(List.of("CSC207", "CSC236")),
                new ArrayList<>(List.of("Java", "SQL")),
                new ArrayList<>(List.of(favourites)));

        assertEquals("alice", student.getName());
        assertEquals("pw", student.getPassword());
        assertEquals(List.of("CSC207", "CSC236"), student.getCourses());
        assertEquals(List.of("Java", "SQL"), student.getSkills());
        assertEquals(List.of(favourites), student.getJobGroups());
    }

    @Test
    void fourArgConstructorHasNoJobGroups() {
        Student student = new Student("alice", "pw",
                new ArrayList<>(List.of("CSC207")), new ArrayList<>(List.of("Java")));

        assertEquals(List.of("CSC207"), student.getCourses());
        assertEquals(List.of("Java"), student.getSkills());
        assertTrue(student.getJobGroups().isEmpty());
    }

    @Test
    void twoArgConstructorHasEmptyCollections() {
        Student student = new Student("alice", "pw");

        assertEquals("alice", student.getName());
        assertEquals("pw", student.getPassword());
        assertTrue(student.getCourses().isEmpty());
        assertTrue(student.getSkills().isEmpty());
        assertTrue(student.getJobGroups().isEmpty());
    }

    // ---------- Validation ----------

    @Test
    void emptyNameThrows() {
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> new Student("", "pw"));
        assertEquals("Username cannot be empty", e.getMessage());
    }

    @Test
    void emptyPasswordThrows() {
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> new Student("alice", ""));
        assertEquals("Password cannot be empty", e.getMessage());
    }

    @Test
    void emptyNameThrowsViaEveryConstructor() {
        assertThrows(IllegalArgumentException.class,
                () -> new Student("", "pw", new ArrayList<>(), new ArrayList<>()));
        assertThrows(IllegalArgumentException.class,
                () -> new Student("", "pw", new ArrayList<>(), new ArrayList<>(), new ArrayList<>()));
    }

    @Test
    void nullCollectionsThrowNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> new Student("alice", "pw", null, new ArrayList<>(), new ArrayList<>()));
        assertThrows(NullPointerException.class,
                () -> new Student("alice", "pw", new ArrayList<>(), null, new ArrayList<>()));
        assertThrows(NullPointerException.class,
                () -> new Student("alice", "pw", new ArrayList<>(), new ArrayList<>(), null));
    }

    // ---------- Defensive copies ----------

    @Test
    void constructorCopiesInputLists() {
        ArrayList<String> courses = new ArrayList<>(List.of("CSC207"));
        ArrayList<String> skills = new ArrayList<>(List.of("Java"));
        ArrayList<JobGroup> groups = new ArrayList<>();

        Student student = new Student("alice", "pw", courses, skills, groups);
        courses.add("CSC108");
        skills.add("Python");
        groups.add(group("Late"));

        assertEquals(List.of("CSC207"), student.getCourses());
        assertEquals(List.of("Java"), student.getSkills());
        assertTrue(student.getJobGroups().isEmpty());
    }

    @Test
    void gettersReturnCopies() {
        Student student = new Student("alice", "pw",
                new ArrayList<>(List.of("CSC207")), new ArrayList<>(List.of("Java")));

        student.getCourses().add("CSC108");
        student.getSkills().add("Python");
        student.getJobGroups().add(group("Sneaky"));

        assertEquals(List.of("CSC207"), student.getCourses());
        assertEquals(List.of("Java"), student.getSkills());
        assertTrue(student.getJobGroups().isEmpty());
    }

    @Test
    void gettersReturnNewListEachCall() {
        Student student = new Student("alice", "pw");

        assertNotSame(student.getCourses(), student.getCourses());
        assertNotSame(student.getSkills(), student.getSkills());
        assertNotSame(student.getJobGroups(), student.getJobGroups());
    }

    // ---------- addJobGroup ----------

    @Test
    void addJobGroupAppendsGroup() {
        Student student = new Student("alice", "pw");
        JobGroup first = group("First");
        JobGroup second = group("Second");

        student.addJobGroup(first);
        student.addJobGroup(second);

        assertEquals(List.of(first, second), student.getJobGroups());
    }

    @Test
    void addJobGroupAllowsDuplicateNames() {
        Student student = new Student("alice", "pw");

        student.addJobGroup(group("Same"));
        student.addJobGroup(group("Same"));

        assertEquals(2, student.getJobGroups().size());
    }

    // ---------- getJobGroup ----------

    @Test
    void getJobGroupFindsExactName() {
        Student student = new Student("alice", "pw");
        JobGroup favourites = group("Favourites");
        student.addJobGroup(favourites);

        assertSame(favourites, student.getJobGroup("Favourites"));
    }

    @Test
    void getJobGroupIgnoresCase() {
        Student student = new Student("alice", "pw");
        JobGroup favourites = group("Favourites");
        student.addJobGroup(favourites);

        assertSame(favourites, student.getJobGroup("fAvOuRiTeS"));
    }

    @Test
    void getJobGroupTrimsSearchName() {
        Student student = new Student("alice", "pw");
        JobGroup favourites = group("Favourites");
        student.addJobGroup(favourites);

        assertSame(favourites, student.getJobGroup("  Favourites \n"));
    }

    @Test
    void getJobGroupReturnsNullWhenMissing() {
        Student student = new Student("alice", "pw");
        student.addJobGroup(group("Favourites"));

        assertNull(student.getJobGroup("Applied"));
    }

    @Test
    void getJobGroupReturnsNullWhenStudentHasNoGroups() {
        assertNull(new Student("alice", "pw").getJobGroup("Anything"));
    }

    @Test
    void getJobGroupReturnsFirstMatchWhenNamesDuplicate() {
        Student student = new Student("alice", "pw");
        JobGroup first = group("Same");
        JobGroup second = group("Same");
        student.addJobGroup(first);
        student.addJobGroup(second);

        assertSame(first, student.getJobGroup("same"));
    }

    @Test
    void getJobGroupWithNullNameThrows() {
        Student student = new Student("alice", "pw");
        student.addJobGroup(group("Favourites"));

        assertThrows(NullPointerException.class, () -> student.getJobGroup(null));
    }

    @Test
    void jobGroupFromGetterSharesStateWithStudent() {
        // JobGroup is mutable and only the list is copied, so the groups themselves are shared.
        Student student = new Student("alice", "pw");
        student.addJobGroup(group("Favourites"));

        student.getJobGroups().get(0).addJob(job("Dev"));

        assertEquals(1, student.getJobGroup("Favourites").getJobs().size());
    }
}