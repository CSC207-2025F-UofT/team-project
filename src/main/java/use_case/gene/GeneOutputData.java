package use_case.gene;

import entity.Gene;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class GeneOutputData {

    private final List<GeneInfo> genes;
    private final String message;
    private final boolean dataChanged;

    public GeneOutputData(List<Gene> genes,
                          String message,
                          boolean dataChanged) {

        List<GeneInfo> result = new ArrayList<>();

        for (Gene gene : genes) {
            result.add(new GeneInfo(gene));
        }

        this.genes = List.copyOf(result);
        this.message = message;
        this.dataChanged = dataChanged;
    }

    public List<GeneInfo> getGenes() {
        return genes;
    }

    public String getMessage() {
        return message;
    }

    public boolean isDataChanged() {
        return dataChanged;
    }

    public static class GeneInfo {

        private final String id;
        private final String name;
        private final Set<String> orthologNames;

        public GeneInfo(Gene gene) {
            this.id = gene.getId();
            this.name = gene.getName();
            this.orthologNames =
                    Set.copyOf(gene.getOrthologNames());
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public Set<String> getOrthologNames() {
            return orthologNames;
        }
    }
}
