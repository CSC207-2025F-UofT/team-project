package interface_adapter.organize_paper;

import java.util.List;
import java.util.Map;

public class OrganizePaperState {
    private Map<String, List<String>> paperTags = Map.of();
    private Map<String, String> geneNames = Map.of();
    private String message = "";

    public Map<String, List<String>> getPaperTags() {
        return paperTags;
    }

    public void setPaperTags(Map<String, List<String>> paperTags) {
        this.paperTags = paperTags;
    }

    public Map<String, String> getGeneNames() {
        return geneNames;
    }

    public void setGeneNames(Map<String, String> geneNames) {
        this.geneNames = geneNames;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
