package interface_adapter.data_access;

import org.json.JSONArray;
import org.json.JSONObject;

public class GitHubFile {
    private final JSONArray content;
    private final String sha;
    private final String path;

    public GitHubFile(JSONArray content, String sha, String path) {
        this.content = content;
        this.sha = sha;
        this.path = path;
    }

    public void addObject(JSONObject object){
        content.put(object);
    }

    public String getSha() {
        return sha;
    }

    public JSONArray getContent() {
        return content;
    }

    public String getPath() {
        return path;
    }
}
