package use_case.gene;

public interface GenePaperReferenceDataAccessInterface {

    /**
     * @throws IllegalStateException if the current account's paper references cannot be checked.
     */
    boolean hasAssociatedPapers(String geneId);
}
