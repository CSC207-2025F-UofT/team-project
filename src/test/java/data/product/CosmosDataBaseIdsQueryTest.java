package data.product;

import com.azure.cosmos.models.SqlParameter;
import com.azure.cosmos.models.SqlQuerySpec;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CosmosDataBaseIdsQueryTest {

    @Test
    void idsQueryBindsEachIdAsAParameter() {
        SqlQuerySpec query = CosmosDataBase.buildIdsQuery(List.of("p1", "p2"));

        assertTrue(query.getQueryText().contains("WHERE c.id IN ("));
        List<Object> values = new ArrayList<>();
        for (SqlParameter parameter : query.getParameters()) {
            values.add(parameter.getValue(String.class));
        }
        assertEquals(List.of("p1", "p2"), values);
    }

    @Test
    void idsAreNeverInlinedIntoQueryText() {
        SqlQuerySpec query = CosmosDataBase.buildIdsQuery(List.of("x' OR 1=1 --"));

        assertFalse(query.getQueryText().contains("OR 1=1"));
    }

    @Test
    void idsQueryLeavesOutEmbeddings() {
        String text = CosmosDataBase.buildIdsQuery(List.of("p1")).getQueryText();

        assertFalse(text.contains("embedding"));
        assertFalse(text.contains("oklab"));
    }
}
