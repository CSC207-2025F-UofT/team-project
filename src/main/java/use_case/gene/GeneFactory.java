package use_case.gene;

import entity.Gene;
import java.util.Set;

public class GeneFactory {

    public Gene create(String name, Set<String> orthologNames) {
        return new Gene(name, orthologNames);
    }
}