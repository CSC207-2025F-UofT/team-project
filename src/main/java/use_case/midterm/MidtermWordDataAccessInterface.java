package use_case.midterm;

import java.util.List;

/**
 * Where the midterm gets its words from. The use case only needs the
 * whole list; it picks the ones for a paper itself.
 */
public interface MidtermWordDataAccessInterface {

    /** @return every word a midterm can ask for, with no word in it twice */
    List<String> getWords();
}
