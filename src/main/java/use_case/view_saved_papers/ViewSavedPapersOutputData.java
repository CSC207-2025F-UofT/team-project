package use_case.view_saved_papers;

import java.util.List;

public class ViewSavedPapersOutputData {
    private final List<String> savedUrls;

    public ViewSavedPapersOutputData(List<String> savedUrls) {
        this.savedUrls = List.copyOf(savedUrls);
    }

    public List<String> getSavedUrls() {
        return savedUrls;
    }
}
