package data_access;

import entity.PaperLibrary;
import use_case.view_saved_papers.ViewSavedPapersDataAccessInterface;
import use_case.organize_paper.OrganizePaperDataAccessInterface;
import use_case.remove_paper.RemovePaperDataAccessInterface;
import use_case.save_paper.SavePaperDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

public class InMemoryPaperLibraryDataAccess implements SavePaperDataAccessInterface, RemovePaperDataAccessInterface,
        OrganizePaperDataAccessInterface, ViewSavedPapersDataAccessInterface,
        use_case.view_papers_by_gene.ViewPapersByGeneDataAccessInterface {
    private final Map<String, PaperLibrary> libraries = new HashMap<>();

    @Override
    public PaperLibrary loadLibrary(String userId) {
        PaperLibrary library = libraries.get(userId);
        if (library == null) {
            return new PaperLibrary();
        }
        return library;
    }

    @Override
    public void saveLibrary(String userId, PaperLibrary library) {
        libraries.put(userId, library);
    }
}
