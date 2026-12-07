package use_case.remove_paper;

public class RemovePaperInputData {
    private final String url;

    public RemovePaperInputData(String url) {
        this.url = url;
    }

    public String getUrl() {
        return this.url;
    }
}
