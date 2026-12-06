package interface_adapter.gene;

import java.util.List;
import use_case.gene.GeneOutputData.GeneInfo;

public class GeneState {

    private final List<GeneInfo> genes;
    private final String message;
    private final String errorMessage;

    public GeneState() {
        this(List.of(), "", "");
    }

    public GeneState(List<GeneInfo> genes,
                     String message,
                     String errorMessage) {

        this.genes = List.copyOf(genes);
        this.message = message;
        this.errorMessage = errorMessage;
    }

    public List<GeneInfo> getGenes() {
        return genes;
    }

    public String getMessage() {
        return message;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}