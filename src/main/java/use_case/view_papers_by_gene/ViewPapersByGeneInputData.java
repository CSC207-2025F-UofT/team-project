package use_case.view_papers_by_gene;

public class ViewPapersByGeneInputData {
    private final String geneName;

    public ViewPapersByGeneInputData(String geneName) {
        this.geneName = geneName == null ? "" : geneName.trim();
    }

    public String getGeneName() {
        return geneName;
    }
}
