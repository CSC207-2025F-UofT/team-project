package use_case.search_paper;

import entity.SearchedPaper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Use Case Interactor that queries multiple paper sources, deduplicates overlapping papers,
 * reranks results by query/gene relevance across sources, and truncates to {@code maxCount}.
 */
public class SearchPaperInteractor implements SearchPaperInputBoundary {
    private final SearchPaperOutputBoundary searchPaperOutputBoundary;
    private final ArrayList<SearchPaperDataAccessInterface> searchPaperDataAccessObjects;

    public SearchPaperInteractor(SearchPaperOutputBoundary searchPaperOutputBoundary) {
        this(searchPaperOutputBoundary, new ArrayList<>());
    }

    public SearchPaperInteractor(
            SearchPaperOutputBoundary searchPaperOutputBoundary,
            List<SearchPaperDataAccessInterface> dataAccessObjects) {
        this.searchPaperOutputBoundary = Objects.requireNonNull(
                searchPaperOutputBoundary, "searchPaperOutputBoundary must not be null");
        this.searchPaperDataAccessObjects = new ArrayList<>();
        if (dataAccessObjects != null) {
            for (SearchPaperDataAccessInterface dao : dataAccessObjects) {
                if (dao != null) {
                    this.searchPaperDataAccessObjects.add(dao);
                }
            }
        }
    }

    public void addDataAccessObject(SearchPaperDataAccessInterface searchPaperDataAccessObject) {
        if (searchPaperDataAccessObject != null) {
            searchPaperDataAccessObjects.add(searchPaperDataAccessObject);
        }
    }

    @Override
    public void execute(SearchPaperInputData searchPaperInputData) {
        if (searchPaperInputData == null || searchPaperInputData.getQuery() == null
                || searchPaperInputData.getQuery().trim().isEmpty()) {
            searchPaperOutputBoundary.prepareFailView("Search query cannot be empty.");
            return;
        }

        int maxCount = searchPaperInputData.getMaxCount();
        if (maxCount <= 0) {
            searchPaperOutputBoundary.prepareFailView("Maximum paper count must be greater than zero.");
            return;
        }

        if (searchPaperDataAccessObjects.isEmpty()) {
            searchPaperOutputBoundary.prepareFailView("No paper data sources are configured.");
            return;
        }

        String cleanQuery = searchPaperInputData.getQuery().trim();
        List<RankedCandidate> rawCandidates = new ArrayList<>();
        int successfulSources = 0;
        String firstErrorMessage = null;

        for (SearchPaperDataAccessInterface dao : searchPaperDataAccessObjects) {
            try {
                ArrayList<SearchedPaper> sourcePapers = dao.searchPaper(cleanQuery, maxCount);
                successfulSources++;
                if (sourcePapers != null) {
                    for (int rank = 0; rank < sourcePapers.size(); rank++) {
                        SearchedPaper paper = sourcePapers.get(rank);
                        if (paper != null) {
                            rawCandidates.add(new RankedCandidate(paper, rank));
                        }
                    }
                }
            } catch (Exception ex) {
                if (firstErrorMessage == null) {
                    firstErrorMessage = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
                }
            }
        }

        if (successfulSources == 0) {
            searchPaperOutputBoundary.prepareFailView("Failed to search papers: " + firstErrorMessage);
            return;
        }

        List<MergedCandidate> deduplicated = deduplicateCandidates(rawCandidates);
        List<SearchedPaper> rerankedAndTruncated = rerankAndTruncate(deduplicated, cleanQuery, maxCount);

        SearchPaperOutputData outputData = new SearchPaperOutputData(
                cleanQuery, new ArrayList<>(rerankedAndTruncated));
        searchPaperOutputBoundary.prepareSuccessView(outputData);
    }

    private List<MergedCandidate> deduplicateCandidates(List<RankedCandidate> candidates) {
        List<MergedCandidate> uniqueList = new ArrayList<>();
        Map<String, MergedCandidate> byDoi = new HashMap<>();
        Map<String, MergedCandidate> byTitle = new HashMap<>();

        for (RankedCandidate candidate : candidates) {
            SearchedPaper paper = candidate.paper;
            String doiKey = normalizeDoiKey(paper.getDOI());
            String titleKey = normalizeTitleKey(paper.getTitle());

            MergedCandidate existing = null;
            if (!doiKey.isEmpty()) {
                existing = byDoi.get(doiKey);
            }
            if (existing == null && !titleKey.isEmpty()) {
                existing = byTitle.get(titleKey);
            }

            if (existing == null) {
                MergedCandidate created = new MergedCandidate(paper, candidate.sourceRank, uniqueList.size());
                uniqueList.add(created);
                if (!doiKey.isEmpty()) {
                    byDoi.put(doiKey, created);
                }
                if (!titleKey.isEmpty()) {
                    byTitle.put(titleKey, created);
                }
            } else {
                existing.mergeWith(paper, candidate.sourceRank);
                String mergedDoiKey = normalizeDoiKey(existing.doi);
                String mergedTitleKey = normalizeTitleKey(existing.title);
                if (!mergedDoiKey.isEmpty()) {
                    byDoi.putIfAbsent(mergedDoiKey, existing);
                }
                if (!mergedTitleKey.isEmpty()) {
                    byTitle.putIfAbsent(mergedTitleKey, existing);
                }
            }
        }

        return uniqueList;
    }

    private List<SearchedPaper> rerankAndTruncate(
            List<MergedCandidate> candidates, String cleanQuery, int maxCount) {
        if (candidates.isEmpty()) {
            return new ArrayList<>();
        }

        String queryLower = cleanQuery.toLowerCase(Locale.ROOT);
        String queryDoiKey = normalizeDoiKey(cleanQuery);
        List<String> queryTokens = tokenizeQuery(queryLower);

        for (MergedCandidate candidate : candidates) {
            candidate.score = computeRelevanceScore(candidate, queryLower, queryDoiKey, queryTokens);
        }

        candidates.sort(Comparator
                .comparingDouble((MergedCandidate c) -> c.score).reversed()
                .thenComparingInt(c -> c.bestSourceRank)
                .thenComparingInt(c -> c.insertionOrder));

        int limit = Math.min(candidates.size(), maxCount);
        List<SearchedPaper> result = new ArrayList<>(limit);
        for (int i = 0; i < limit; i++) {
            result.add(candidates.get(i).toSearchedPaper());
        }
        return result;
    }

    private double computeRelevanceScore(
            MergedCandidate candidate,
            String queryLower,
            String queryDoiKey,
            List<String> queryTokens) {
        double score = 0.0;

        String candidateDoiKey = normalizeDoiKey(candidate.doi);
        if (!queryDoiKey.isEmpty() && queryDoiKey.equals(candidateDoiKey)) {
            score += 100.0;
        }

        String titleLower = candidate.title.toLowerCase(Locale.ROOT);
        String abstractLower = candidate.paperAbstract.toLowerCase(Locale.ROOT);

        if (!queryLower.isEmpty()) {
            if (titleLower.contains(queryLower)) {
                score += 30.0;
            }
            if (abstractLower.contains(queryLower)) {
                score += 12.0;
            }
        }

        Set<String> genesLower = new LinkedHashSet<>();
        for (String gene : candidate.genes) {
            genesLower.add(gene.toLowerCase(Locale.ROOT));
        }

        for (String token : queryTokens) {
            if (genesLower.contains(token)) {
                score += 20.0;
            }
            if (containsWord(titleLower, token)) {
                score += 10.0;
            }
            if (containsWord(abstractLower, token)) {
                score += 4.0;
            }
        }

        // Cross-source boost when both PubMed and arXiv surfaced the same paper.
        if (candidate.sourceMatches > 1) {
            score += 5.0 * (candidate.sourceMatches - 1);
        }
        if (!candidate.genes.isEmpty()) {
            score += 3.0;
        }
        if (!candidate.doi.isEmpty()) {
            score += 2.0;
        }

        // Preserve relative API ranking as a smooth tie-breaker so top hits interleave fairly.
        score += 1.0 / (1.0 + candidate.bestSourceRank);
        return score;
    }

    private static List<String> tokenizeQuery(String queryLower) {
        String[] rawParts = queryLower.split("[^a-z0-9]+");
        Set<String> uniqueTokens = new LinkedHashSet<>();
        for (String part : rawParts) {
            if (part.length() >= 2) {
                uniqueTokens.add(part);
            }
        }
        return new ArrayList<>(uniqueTokens);
    }

    private static boolean containsWord(String textLower, String tokenLower) {
        if (textLower.isEmpty() || tokenLower.isEmpty()) {
            return false;
        }
        int index = textLower.indexOf(tokenLower);
        while (index >= 0) {
            boolean startBoundary = index == 0 || !Character.isLetterOrDigit(textLower.charAt(index - 1));
            int end = index + tokenLower.length();
            boolean endBoundary = end == textLower.length() || !Character.isLetterOrDigit(textLower.charAt(end));
            if (startBoundary && endBoundary) {
                return true;
            }
            index = textLower.indexOf(tokenLower, index + 1);
        }
        return false;
    }

    private static String normalizeDoiKey(String rawDoi) {
        if (rawDoi == null) {
            return "";
        }
        String cleaned = rawDoi.trim().toLowerCase(Locale.ROOT);
        if (cleaned.startsWith("https://doi.org/")) {
            cleaned = cleaned.substring("https://doi.org/".length());
        } else if (cleaned.startsWith("http://doi.org/")) {
            cleaned = cleaned.substring("http://doi.org/".length());
        } else if (cleaned.startsWith("doi:")) {
            cleaned = cleaned.substring("doi:".length()).trim();
        }
        return cleaned;
    }

    private static String normalizeTitleKey(String rawTitle) {
        if (rawTitle == null) {
            return "";
        }
        return rawTitle.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim();
    }

    private static String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }

    private static final class RankedCandidate {
        private final SearchedPaper paper;
        private final int sourceRank;

        private RankedCandidate(SearchedPaper paper, int sourceRank) {
            this.paper = paper;
            this.sourceRank = sourceRank;
        }
    }

    private static final class MergedCandidate {
        private String doi;
        private String title;
        private String authors;
        private String paperAbstract;
        private String link;
        private final ArrayList<String> genes = new ArrayList<>();
        private final Set<String> seenGenesLower = new LinkedHashSet<>();
        private int bestSourceRank;
        private int sourceMatches = 1;
        private final int insertionOrder;
        private double score;

        private MergedCandidate(SearchedPaper paper, int sourceRank, int insertionOrder) {
            this.doi = safeTrim(paper.getDOI());
            this.title = safeTrim(paper.getTitle());
            this.authors = safeTrim(paper.getAuthors());
            this.paperAbstract = safeTrim(paper.getPaperabstract());
            this.link = safeTrim(paper.getLink());
            addGenes(paper.getGenes());
            this.bestSourceRank = sourceRank;
            this.insertionOrder = insertionOrder;
        }

        private void mergeWith(SearchedPaper other, int otherSourceRank) {
            this.sourceMatches++;
            this.bestSourceRank = Math.min(this.bestSourceRank, otherSourceRank);

            String otherDoi = safeTrim(other.getDOI());
            if (this.doi.isEmpty() && !otherDoi.isEmpty()) {
                this.doi = otherDoi;
            }

            String otherTitle = safeTrim(other.getTitle());
            if (this.title.isEmpty() && !otherTitle.isEmpty()) {
                this.title = otherTitle;
            }

            String otherAuthors = safeTrim(other.getAuthors());
            if (this.authors.isEmpty() && !otherAuthors.isEmpty()) {
                this.authors = otherAuthors;
            }

            String otherAbstract = safeTrim(other.getPaperabstract());
            if (otherAbstract.length() > this.paperAbstract.length()) {
                this.paperAbstract = otherAbstract;
            }

            String otherLink = safeTrim(other.getLink());
            if (this.link.isEmpty() && !otherLink.isEmpty()) {
                this.link = otherLink;
            }

            addGenes(other.getGenes());
        }

        private void addGenes(List<String> candidateGenes) {
            if (candidateGenes == null) {
                return;
            }
            for (String gene : candidateGenes) {
                String trimmed = safeTrim(gene);
                if (!trimmed.isEmpty() && seenGenesLower.add(trimmed.toLowerCase(Locale.ROOT))) {
                    genes.add(trimmed);
                }
            }
        }

        private SearchedPaper toSearchedPaper() {
            return new SearchedPaper(doi, title, authors, paperAbstract, new ArrayList<>(genes), link);
        }
    }
}
