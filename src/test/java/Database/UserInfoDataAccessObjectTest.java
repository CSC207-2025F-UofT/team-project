package Database;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import org.junit.Test;
import org.postgresql.util.PGobject;
import UseCases.Core.UserQuestionnaireData;

public class UserInfoDataAccessObjectTest {
    @Test
    public void serializesAndRestoresMixedJsonResponseValues() throws SQLException {
        HashMap<String, Object> responses = new HashMap<>();
        responses.put("favorite", "tea \"with lemon\"");
        responses.put("rating", 4);
        responses.put("average", 4.5);
        responses.put("enabled", true);
        responses.put("skipped", null);
        responses.put("choices", new ArrayList<>(Arrays.asList("coffee", "tea")));
        UserQuestionnaireData data = new UserQuestionnaireData("alice", responses);

        PGobject stored = UserInfoDataAccessObject.toJsonb(data);
        HashMap<String, Object> restored = UserInfoDataAccessObject.fromJson(stored.getValue());

        assertEquals("jsonb", stored.getType());
        assertEquals("tea \"with lemon\"", restored.get("favorite"));
        assertEquals(Long.valueOf(4), restored.get("rating"));
        assertEquals(4.5, (Double) restored.get("average"), 0.0);
        assertEquals(Boolean.TRUE, restored.get("enabled"));
        assertNull(restored.get("skipped"));
        assertEquals(Arrays.asList("coffee", "tea"), restored.get("choices"));
    }

    @Test(expected = SQLException.class)
    public void rejectsJsonThatIsNotAnObject() throws SQLException {
        UserInfoDataAccessObject.fromJson("[]");
    }

    @Test(expected = SQLException.class)
    public void rejectsNullDatabaseResponses() throws SQLException {
        UserInfoDataAccessObject.fromJson(null);
    }
}
