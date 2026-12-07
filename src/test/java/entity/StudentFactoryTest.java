package entity;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StudentFactoryTest {

    private final StudentFactory factory = new StudentFactory();

    @Test
    void createWithAllArgsPassesEverythingThrough() {
        JobGroup group = new JobGroup("Favourites", new ArrayList<>());

        Student student = factory.create("alice", "pw",
                new ArrayList<>(List.of("CSC207")),
                new ArrayList<>(List.of("Java")),
                new ArrayList<>(List.of(group)));

        assertEquals("alice", student.getName());
        assertEquals("pw", student.getPassword());
        assertEquals(List.of("CSC207"), student.getCourses());
        assertEquals(List.of("Java"), student.getSkills());
        assertEquals(List.of(group), student.getJobGroups());
    }

    @Test
    void createWithCoursesAndSkillsHasNoJobGroups() {
        Student student = factory.create("alice", "pw",
                new ArrayList<>(List.of("CSC207")), new ArrayList<>(List.of("Java")));

        assertEquals(List.of("CSC207"), student.getCourses());
        assertEquals(List.of("Java"), student.getSkills());
        assertTrue(student.getJobGroups().isEmpty());
    }

    @Test
    void createWithNameAndPasswordHasEmptyCollections() {
        Student student = factory.create("alice", "pw");

        assertEquals("alice", student.getName());
        assertEquals("pw", student.getPassword());
        assertTrue(student.getCourses().isEmpty());
        assertTrue(student.getSkills().isEmpty());
        assertTrue(student.getJobGroups().isEmpty());
    }

    @Test
    void eachCallReturnsANewStudent() {
        assertNotSame(factory.create("alice", "pw"), factory.create("alice", "pw"));
    }

    @Test
    void factoryPropagatesValidationErrors() {
        assertThrows(IllegalArgumentException.class, () -> factory.create("", "pw"));
        assertThrows(IllegalArgumentException.class, () -> factory.create("alice", ""));
    }
}