package interface_adapter.gene;

import use_case.gene.GeneInteractionOutputData.InteractionInfo;

import java.util.List;

public class GeneInteractionState {

    private final List<InteractionInfo> interactions;
    private final String message;
    private final String errorMessage;

    public GeneInteractionState() {
        this(List.of(), "", "");
    }

    public GeneInteractionState(
            List<InteractionInfo> interactions,
            String message,
            String errorMessage) {

        this.interactions = List.copyOf(interactions);
        this.message = message;
        this.errorMessage = errorMessage;
    }

    public List<InteractionInfo> getInteractions() {
        return interactions;
    }

    public String getMessage() {
        return message;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}