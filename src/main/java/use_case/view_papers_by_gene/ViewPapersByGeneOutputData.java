package use_case.view_papers_by_gene;

import java.util.List;

public class ViewPapersByGeneOutputData {
    private final List<String> savedUrls;

    public ViewPapersByGeneOutputData(List<String> savedUrls) {
        this.savedUrls = List.copyOf(savedUrls);
    }

    public List<String> getSavedUrls() {
        return savedUrls;
    }
}
