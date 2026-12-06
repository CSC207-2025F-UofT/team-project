package interface_adapter.view_papers_by_gene;

import java.util.List;

public class ViewPapersByGeneState {
    private List<String> savedUrls = List.of();
    private String message = "Enter a gene name to find saved papers.";

    public List<String> getSavedUrls() {
        return savedUrls;
    }

    public void setSavedUrls(List<String> urls) {
        savedUrls = List.copyOf(urls);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
