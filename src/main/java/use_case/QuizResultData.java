package use_case;

import java.time.LocalDate;
import java.util.List;

/** A saved quiz result's fields for crossing use case boundaries. */
public record QuizResultData(String userName, LocalDate dateTaken,
                             List<Integer> chosenIndices, String libraryId) {
    public QuizResultData {
        chosenIndices = List.copyOf(chosenIndices);
    }
}
