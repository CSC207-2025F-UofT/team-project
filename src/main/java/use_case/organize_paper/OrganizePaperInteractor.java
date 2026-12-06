package use_case.organize_paper;

import entity.Gene;
import entity.PaperLibrary;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import use_case.gene.GeneDataAccessInterface;

/**
 * Adds existing genes to a saved paper in the current user's single library.
 */
public class OrganizePaperInteractor implements OrganizePaperInputBoundary {
    private final OrganizePaperDataAccessInterface libraries;
    private final GeneDataAccessInterface genes;
    private final OrganizePaperOutputBoundary presenter;
    private final String userId;

    // The gene DAO must be the current user's gene collection (shared with story 3.1).
    public OrganizePaperInteractor(OrganizePaperDataAccessInterface libraries,
                                   GeneDataAccessInterface genes,
                                   OrganizePaperOutputBoundary presenter, String userId) {
        this.libraries = libraries;
        this.genes = genes;
        this.presenter = presenter;
        this.userId = userId;
    }

    @Override
    public void load() {
        presenter.prepareLibraryView(createOutput(libraries.loadLibrary(userId)));
    }

    @Override
    public void execute(OrganizePaperInputData inputData) {
        final PaperLibrary library = libraries.loadLibrary(userId);
        final String url = inputData.getUrl();
        if (url == null || !library.containsPaper(url)) {
            presenter.prepareFailView("Select a paper saved in your library.");
            return;
        }
        final List<String> geneIds = inputData.getGeneIds();
        if (geneIds.isEmpty()) {
            presenter.prepareFailView("Select at least one gene tag.");
            return;
        }
        // Validate the entire selection first, so an invalid gene cannot cause a partial update.
        for (String geneId : geneIds) {
            if (geneId == null || !genes.existsById(geneId)) {
                presenter.prepareFailView("A selected gene no longer exists. Refresh and select again.");
                return;
            }
        }
        boolean changed = false;
        for (String geneId : geneIds) {
            if (library.addGeneTag(url, geneId)) {
                changed = true;
            }
        }
        if (!changed) {
            presenter.prepareFailView("This paper already has all the selected gene tags.");
            return;
        }
        libraries.saveLibrary(userId, library);
        presenter.prepareSuccessView(createOutput(library));
    }

    private OrganizePaperOutputData createOutput(PaperLibrary library) {
        final Map<String, List<String>> paperTags = new LinkedHashMap<>();
        for (String url : library.getSavedUrls()) {
            paperTags.put(url, library.getGeneTags(url));
        }
        final Map<String, String> geneNames = new LinkedHashMap<>();
        for (Gene gene : genes.getAllGenes()) {
            geneNames.put(gene.getId(), gene.getName());
        }
        return new OrganizePaperOutputData(paperTags, geneNames);
    }
}
