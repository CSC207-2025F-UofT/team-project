package data_access;

import entity.Gene;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.Set;

public class GeneMapper {

    public JSONObject toJSON(Gene gene) {

        JSONObject json = new JSONObject();

        json.put("id", gene.getId());
        json.put("name", gene.getName());
        json.put("orthologNames",
                new JSONArray(gene.getOrthologNames()));

        return json;
    }

    public Gene fromJSON(JSONObject json) {

        String id = json.getString("id");
        String name = json.getString("name");

        Set<String> orthologNames = new HashSet<>();

        JSONArray array = json.getJSONArray("orthologNames");

        for (int i = 0; i < array.length(); i++) {
            orthologNames.add(array.getString(i));
        }

        return new Gene(id, name, orthologNames);
    }
}