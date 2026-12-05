package use_case.generate_outfit;

import java.util.List;

public class GenerateOutfitOutputData {

    private final List<String> availableTops;
    private final List<String> availableBottoms;
    private final List<String> availableStyles;


    public GenerateOutfitOutputData(
            List<String> availableTops,
            List<String> availableBottoms,
            List<String> availableStyles) {
        this.availableTops = List.copyOf(availableTops);
        this.availableBottoms = List.copyOf(availableBottoms);
        this.availableStyles = List.copyOf(availableStyles);
    }

    public List<String> getAvailableTops() {return availableTops;}
    public List<String> getAvailableBottoms() {return availableBottoms;}
    public List<String> getAvailableStyles() {return availableStyles;}

}