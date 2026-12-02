package data_access.llm;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONObject;

import entity.ActionType;

/** The poker decision any provider must return for this turn. */
public final class LlmDecisionSchema {
    private LlmDecisionSchema() {
    }

    /** Enum order keeps the choices stable when two turns allow the same actions. */
    public static JSONObject forTurn(List<ActionType> legalActionTypes) {
        Set<ActionType> legal = EnumSet.noneOf(ActionType.class);
        legal.addAll(legalActionTypes);
        JSONArray actions = new JSONArray();
        for (ActionType type : legal) {
            actions.put(type.name());
        }
        JSONObject properties = new JSONObject()
                .put("action", Map.of("type", "string", "enum", actions))
                .put("amount", Map.of("type", "integer"))
                .put("reason", Map.of("type", "string"));
        return new JSONObject()
                .put("type", "object")
                .put("properties", properties)
                .put("required", List.of("action", "amount", "reason"))
                .put("additionalProperties", false);
    }
}
