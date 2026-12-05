package use_case.companion;

import entity.Companion;
import java.io.IOException;

public interface CompanionStorage {
    Companion load() throws IOException;
    void save(Companion companion) throws IOException;
}
