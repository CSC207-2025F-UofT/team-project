package data.product;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductQueryBuilderSelectTest {
    @Test
    void selectsAllFieldsByDefault() {
        assertEquals("SELECT * FROM c", new ProductQueryBuilder().first().build().getQueryText());
    }

    @Test
    void selectedFieldsReplaceTheStar() {
        assertEquals("SELECT TOP 5 c.id, c.title FROM c ORDER BY VectorDistance(c.embedding, @embedding)",
                new ProductQueryBuilder().select(List.of("id", "title"))
                        .nearest(5, new float[] {1f}).build().getQueryText());
    }

    @Test
    void rejectsFieldsThatAreNotPlainPaths() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductQueryBuilder().select(List.of("id, c.embedding")));
    }

    @Test
    void rejectsAnEmptyFieldList() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductQueryBuilder().select(Collections.emptyList()));
    }
}
