package use_case.find_matches;

import entity.Library;
import entity.QuizResult;

import java.util.List;

public interface FindMatchesDataAccessInterface {

    List<QuizResult> findByLibrary(Library library);

}

// Under Clean Architecture, out interactor should not directly depend on Firebase.
// Instead, it depends on an interface that specifies what data it needs.
// This follows dependency inversion principle!!!