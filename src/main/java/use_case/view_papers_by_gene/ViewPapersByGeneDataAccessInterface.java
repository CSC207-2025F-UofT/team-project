package use_case.view_papers_by_gene;

import entity.PaperLibrary;

public interface ViewPapersByGeneDataAccessInterface {
    PaperLibrary loadLibrary(String userId);
}
