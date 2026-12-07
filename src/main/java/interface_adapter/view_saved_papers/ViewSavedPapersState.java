package interface_adapter.view_saved_papers;

import java.util.List;

public class ViewSavedPapersState {
    private List<String> savedUrls = List.of();
    private String message = "";

    public List<String> getSavedUrls() {
        return savedUrls;
    }

    public void setSavedUrls(List<String> savedUrls) {
        this.savedUrls = List.copyOf(savedUrls);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
