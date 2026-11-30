package data_access;

import entity.Gene;
import use_case.gene.GeneDataAccessInterface;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GeneDataAccessObject implements GeneDataAccessInterface {

    private final List<Gene> genes = new ArrayList<>();

    @Override
    public void save(Gene gene) {
        for (int i = 0; i < genes.size(); i++) {
            if (genes.get(i).getId().equals(gene.getId())) {
                genes.set(i, gene);
                return;
            }
        }

        genes.add(gene);
    }

    @Override
    public void delete(String id) {
        genes.removeIf(gene -> gene.getId().equals(id));
    }

    @Override
    public Gene getGeneById(String id) {
        for (Gene gene : genes) {
            if (gene.getId().equals(id)) {
                return gene;
            }
        }

        return null;
    }

    @Override
    public Gene getGeneByName(String name) {
        if (name == null) {
            return null;
        }

        for (Gene gene : genes) {
            if (gene.getName().equals(name.trim())) {
                return gene;
            }
        }

        return null;
    }

    @Override
    public List<Gene> searchGene(String keyword) {
        List<Gene> results = new ArrayList<>();

        if (keyword == null) {
            return results;
        }

        String query = keyword.trim().toLowerCase(Locale.ROOT);

        for (Gene gene : genes) {

            if (gene.getName().toLowerCase(Locale.ROOT).contains(query)) {
                results.add(gene);
                continue;
            }

            for (String ortholog : gene.getOrthologNames()) {
                if (ortholog.toLowerCase(Locale.ROOT).contains(query)) {
                    results.add(gene);
                    break;
                }
            }
        }

        return results;
    }

    @Override
    public boolean existsById(String id) {
        return getGeneById(id) != null;
    }

    @Override
    public boolean existsByName(String name) {
        return getGeneByName(name) != null;
    }

    @Override
    public List<Gene> getAllGenes() {
        return new ArrayList<>(genes);
    }
}