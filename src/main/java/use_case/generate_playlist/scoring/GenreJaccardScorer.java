package use_case.generate_playlist.scoring;

import entity.AudioFeatures;
import entity.Song;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Leaf scorer in the Composite pattern that evaluates genre overlap between a
 * candidate track and the user's liked-song genre profile.
 */
public class GenreJaccardScorer implements SimilarityScorer {

    @Override
    public ScoreResult score(Song candidate,
                             AudioFeatures candidateFeatures,
                             TasteProfile tasteProfile) {
        if (candidate == null
                || candidate.getGenres().isEmpty()
                || tasteProfile == null
                || tasteProfile.getGenreCounts().isEmpty()) {
            return ScoreResult.unavailable();
        }

        final Map<String, Integer> userGenres = tasteProfile.getGenreCounts();
        final Set<String> candidateSet = new HashSet<>();
        for (String genre : candidate.getGenres()) {
            if (genre != null && !genre.trim().isEmpty()) {
                candidateSet.add(genre.trim().toLowerCase());
            }
        }
        if (candidateSet.isEmpty()) {
            return ScoreResult.unavailable();
        }

        int maxFrequency = 1;
        for (int count : userGenres.values()) {
            if (count > maxFrequency) {
                maxFrequency = count;
            }
        }

        double matchedWeight = 0.0;
        final List<String> matchedGenres = new ArrayList<>();
        for (String genre : candidateSet) {
            if (userGenres.containsKey(genre)) {
                final double relativeImportance =
                        (double) userGenres.get(genre) / maxFrequency;
                matchedWeight += 0.5 + 0.5 * relativeImportance;
                matchedGenres.add(genre);
            }
        }

        final double score = matchedWeight / candidateSet.size();
        final String explanation = matchedGenres.isEmpty()
                ? "New genre exploration"
                : "Genre match: " + String.join(", ", matchedGenres);
        return ScoreResult.of(score, explanation);
    }
}