package interface_adapter.save_paper;

import entity.Paper;
import java.util.List;

/**
 * The state for the SavePaper View Model.
 */
public class SavePaperState {
    private List<Paper> papers = List.of();

    public List<Paper> getPapers() {
        return papers;
    }

    public void setPapers(List<Paper> papers) {
        this.papers = List.copyOf(papers);
    }

    private String message = "";

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
