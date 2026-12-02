package use_case.view_papers_by_gene;

import entity.PaperLibrary;
import use_case.gene.GeneDataAccessInterface;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Resolves a gene name to tag IDs, then searches only the current user's saved papers. */
public class ViewPapersByGeneInteractor implements ViewPapersByGeneInputBoundary {
    private final ViewPapersByGeneDataAccessInterface libraries;
    private final GeneDataAccessInterface genes;
    private final ViewPapersByGeneOutputBoundary presenter;
    private final String userId;

    public ViewPapersByGeneInteractor(ViewPapersByGeneDataAccessInterface libraries,
                                     GeneDataAccessInterface genes,
                                     ViewPapersByGeneOutputBoundary presenter, String userId) {
        this.libraries = libraries;
        this.genes = genes;
        this.presenter = presenter;
        this.userId = userId;
    }

    @Override
    public void execute(ViewPapersByGeneInputData input) {
        if (input.getGeneName().isEmpty()) {
            presenter.prepareFailView("Enter a gene name.");
            return;
        }
        final Set<String> ids = genes.searchGene(input.getGeneName()).stream()
                .filter(gene -> gene.getName().equalsIgnoreCase(input.getGeneName())
                        || gene.getOrthologNames().stream()
                                .anyMatch(name -> name.equalsIgnoreCase(input.getGeneName())))
                .map(gene -> gene.getId()).collect(Collectors.toSet());
        final PaperLibrary library = libraries.loadLibrary(userId);
        final List<String> urls = library.getSavedUrls().stream()
                .filter(url -> library.getGeneTags(url).stream().anyMatch(ids::contains))
                .collect(Collectors.toList());
        presenter.prepareSuccessView(new ViewPapersByGeneOutputData(urls));
    }
}
