package use_case.find_matches;

import use_case.QuizResultData;

import java.util.List;

public interface FindMatchesDataAccessInterface {
    List<QuizResultData> findByLibrary(String libraryId);
}

// Under Clean Architecture, out interactor should not directly depend on Firebase.
// Instead, it depends on an interface that specifies what data it needs.
// This follows dependency inversion principle!!!