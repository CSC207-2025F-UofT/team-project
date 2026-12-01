package use_case.gene;

import entity.Gene;

public class GeneInteractor implements GeneInputBoundary {

    private final GeneDataAccessInterface geneDAO;
    private final GeneInteractionDataAccessInterface interactionDAO;
    private final GenePaperReferenceDataAccessInterface paperReferenceDAO;
    private final GeneFactory geneFactory;
    private final GeneOutputBoundary presenter;

    public GeneInteractor(
            GeneDataAccessInterface geneDAO,
            GeneInteractionDataAccessInterface interactionDAO,
            GenePaperReferenceDataAccessInterface paperReferenceDAO,
            GeneFactory geneFactory,
            GeneOutputBoundary presenter) {

        this.geneDAO = geneDAO;
        this.interactionDAO = interactionDAO;
        this.paperReferenceDAO = paperReferenceDAO;
        this.geneFactory = geneFactory;
        this.presenter = presenter;
    }

    @Override
    public void addGene(AddGeneInputData inputData) {

        Gene gene;

        try {
            gene = geneFactory.create(
                    inputData.getName(),
                    inputData.getOrthologNames());

        } catch (IllegalArgumentException e) {
            presenter.prepareFailView(e.getMessage());
            return;
        }

        if (geneDAO.existsByName(gene.getName())) {
            presenter.prepareFailView(
                    "A gene with this name already exists.");
            return;
        }

        geneDAO.save(gene);

        presentUpdatedGenes("Gene added successfully.");
    }

    @Override
    public void editGene(EditGeneInputData inputData) {

        Gene gene = geneDAO.getGeneById(inputData.getId());

        if (gene == null) {
            presenter.prepareFailView("Gene not found.");
            return;
        }

        Gene updatedGene;

        try {
            updatedGene = new Gene(
                    gene.getId(),
                    inputData.getName(),
                    inputData.getOrthologNames());

        } catch (IllegalArgumentException e) {
            presenter.prepareFailView(e.getMessage());
            return;
        }

        Gene existingGene =
                geneDAO.getGeneByName(updatedGene.getName());

        if (existingGene != null
                && !existingGene.getId().equals(gene.getId())) {

            presenter.prepareFailView(
                    "A gene with this name already exists.");
            return;
        }

        gene.setName(updatedGene.getName());

        for (String ortholog : gene.getOrthologNames()) {
            gene.removeOrtholog(ortholog);
        }

        for (String ortholog : updatedGene.getOrthologNames()) {
            gene.addOrtholog(ortholog);
        }

        geneDAO.save(gene);

        presentUpdatedGenes("Gene updated successfully.");
    }

    @Override
    public void deleteGene(DeleteGeneInputData inputData) {

        String id = inputData.getId();

        if (!geneDAO.existsById(id)) {
            presenter.prepareFailView("Gene not found.");
            return;
        }

        boolean hasPapers;
        try {
            hasPapers = paperReferenceDAO.hasAssociatedPapers(id);
        } catch (IllegalStateException error) {
            presenter.prepareFailView("Could not check paper references. Please try deleting the gene again later.");
            return;
        }
        if (hasPapers) {
            presenter.prepareFailView(
                    "Cannot delete a gene associated with papers.");
            return;
        }

        if (!interactionDAO.getInteractionsByGeneId(id).isEmpty()) {
            presenter.prepareFailView(
                    "Remove associated interactions before deleting this gene.");
            return;
        }

        geneDAO.delete(id);

        presentUpdatedGenes("Gene deleted successfully.");
    }

    @Override
    public void searchGene(SearchGeneInputData inputData) {

        GeneOutputData outputData = new GeneOutputData(
                geneDAO.searchGene(inputData.getKeyword()),
                "",
                false);

        presenter.prepareSuccessView(outputData);
    }

    @Override
    public void getAllGenes() {

        GeneOutputData outputData = new GeneOutputData(
                geneDAO.getAllGenes(),
                "",
                false);

        presenter.prepareSuccessView(outputData);
    }

    private void presentUpdatedGenes(String message) {

        GeneOutputData outputData = new GeneOutputData(
                geneDAO.getAllGenes(),
                message,
                true);

        presenter.prepareSuccessView(outputData);
    }
}
