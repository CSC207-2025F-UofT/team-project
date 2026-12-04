package data.product;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PageCursorTest {
    private static PageCursor<List<String>, String> cursor(List<List<String>> pages) {
        return new PageCursor<>(pages.iterator(), Function.identity());
    }

    @Test
    void readsEveryPageInOrderWithoutContinuationTokens() {
        // Vector search pages from the Cosmos SDK carry no continuation token, so paging must
        // keep reading from the same open query instead of restarting it.
        PageCursor<List<String>, String> cursor = cursor(List.of(
                List.of("a", "b"), List.of("c", "d"), List.of("e")));

        assertEquals(List.of("a", "b"), cursor.nextPage());
        assertTrue(cursor.hasMore());
        assertEquals(List.of("c", "d"), cursor.nextPage());
        assertTrue(cursor.hasMore());
        assertEquals(List.of("e"), cursor.nextPage());
        assertFalse(cursor.hasMore());
    }

    @Test
    void skipsEmptyPagesBetweenResults() {
        PageCursor<List<String>, String> cursor = cursor(List.of(
                Collections.emptyList(), List.of("a"), Collections.emptyList(), List.of("b")));

        assertEquals(List.of("a"), cursor.nextPage());
        assertEquals(List.of("b"), cursor.nextPage());
        assertFalse(cursor.hasMore());
    }

    @Test
    void trailingEmptyPagesEndWithAnEmptyPage() {
        PageCursor<List<String>, String> cursor = cursor(List.of(
                List.of("a"), Collections.emptyList()));

        assertEquals(List.of("a"), cursor.nextPage());
        assertTrue(cursor.hasMore());
        assertEquals(Collections.emptyList(), cursor.nextPage());
        assertFalse(cursor.hasMore());
    }

    @Test
    void noPagesMeansNoResults() {
        PageCursor<List<String>, String> cursor = cursor(Collections.emptyList());

        assertEquals(Collections.emptyList(), cursor.nextPage());
        assertFalse(cursor.hasMore());
    }
}
