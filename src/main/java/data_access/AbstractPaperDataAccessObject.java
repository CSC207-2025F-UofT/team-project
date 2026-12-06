package data_access;

import entity.SearchedPaper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import okhttp3.OkHttpClient;
import use_case.search_paper.SearchPaperDataAccessInterface;

/**
 * Abstract base class implementing the Template Method design pattern for academic paper DAOs.
 *
 * <p>Subclasses provide the source-specific API request/parsing logic in {@link #fetchRawPapers}
 * and may optionally override the {@link #enrichWithSourceAnnotations} hook, while input
 * validation, gene keyword extraction/normalization, and result limiting remain invariant.
 */
public abstract class AbstractPaperDataAccessObject implements SearchPaperDataAccessInterface {

    /**
     * Matches standard HGNC-like alphanumeric gene symbols such as BRCA1, TP53, IL6, SOX2, PIK3CA.
     */
    private static final Pattern ALPHANUMERIC_GENE_PATTERN =
            Pattern.compile("\\b([A-Z]{2,6}[0-9]{1,2}[A-Z]{0,2})\\b");

    private static final Pattern UPPERCASE_WORD_PATTERN =
            Pattern.compile("\\b([A-Z]{3,8})\\b");

    private static final Set<String> KNOWN_DIGITLESS_GENES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "EGFR", "KRAS", "NRAS", "HRAS", "BRAF", "PTEN", "MYC", "APOE", "CFTR",
            "VEGFA", "VEGF", "TNF", "MTOR", "NOTCH", "SHH", "WNT", "VHL", "APC",
            "ATM", "ATR", "CTNNB1", "FLT", "NPM", "KIT", "PDGFRA", "MET", "RET",
            "ALK", "FOXP", "NANOG", "GAPDH", "ACTB", "INS", "ALB", "APP", "BDNF"
    )));

    private static final Set<String> NON_GENE_STOPWORDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "COVID19", "SARS2", "LOG2", "LOG10", "FIG1", "FIG2", "FIG3", "TAB1",
            "UTF8", "SHA256", "GPT3", "GPT4", "RESNET50", "VGG16", "HTTP1", "HTTP2",
            "IPV4", "IPV6", "FP16", "FP32", "INT8", "IC50", "EC50", "LD50", "CO2"
    )));

    protected final OkHttpClient okHttpClient;

    /**
     * Creates a data access object with default Http client.
     */
    protected AbstractPaperDataAccessObject() {
        this(new OkHttpClient());
    }

    /**
     * Create a DAO with passed in Http client for testing purpose.
     *
     * @param okHttpClient the client handling all outbound requests, must not be null.
     */
    protected AbstractPaperDataAccessObject(OkHttpClient okHttpClient) {
        this.okHttpClient = Objects.requireNonNull(okHttpClient, "okHttpClient must not be null");
    }

    /**
     * Template Method that defines the fixed search workflow shared by every data source.
     *
     * <p>The steps are:
     * <ol>
     *   <li>Validate and normalize input parameters.</li>
     *   <li>Fetch raw papers from the concrete data source ({@link #fetchRawPapers}).</li>
     *   <li>Optionally enrich papers with source-specific annotations ({@link #enrichWithSourceAnnotations}).</li>
     *   <li>Extract and deduplicate gene keywords across titles and abstracts.</li>
     *   <li>Cap the returned list to {@code maxCount}.</li>
     * </ol>
     */
    @Override
    public final ArrayList<SearchedPaper> searchPaper(String query, int maxCount) throws Exception {
        String cleanQuery = normalizeQuery(query);
        if (cleanQuery.isEmpty() || maxCount <= 0) {
            return new ArrayList<>();
        }

        List<SearchedPaper> papers = fetchRawPapers(cleanQuery, maxCount);
        if (papers == null || papers.isEmpty()) {
            return new ArrayList<>();
        }

        enrichWithSourceAnnotations(papers);
        extractAndNormalizeGenes(papers);

        return limitResults(papers, maxCount);
    }

    /**
     * Primitive operation implemented by subclasses to query their external API and parse results.
     */
    protected abstract List<SearchedPaper> fetchRawPapers(String cleanQuery, int maxCount) throws Exception;

    /**
     * Optional hook allowing subclasses with dedicated annotation endpoints (e.g., Europe PMC)
     * to attach text-mined annotations before shared gene keyword extraction runs.
     */
    protected void enrichWithSourceAnnotations(List<SearchedPaper> papers) throws Exception {
        // Default no-op hook.
    }

    private String normalizeQuery(String query) {
        return query == null ? "" : query.trim();
    }

    private void extractAndNormalizeGenes(List<SearchedPaper> papers) {
        for (SearchedPaper paper : papers) {
            if (paper == null || paper.getGenes() == null) {
                continue;
            }

            List<String> normalizedGenes = new ArrayList<>();
            Set<String> seenLower = new LinkedHashSet<>();

            // Preserve existing source-annotated genes while deduplicating case-insensitively.
            for (String existingGene : paper.getGenes()) {
                if (existingGene != null) {
                    String trimmed = existingGene.trim();
                    if (!trimmed.isEmpty() && seenLower.add(trimmed.toLowerCase(Locale.ROOT))) {
                        normalizedGenes.add(trimmed);
                    }
                }
            }

            // Shared text extraction so sources without annotation APIs (e.g., arXiv) also capture genes.
            String combinedText = (safeString(paper.getTitle()) + " " + safeString(paper.getPaperabstract())).trim();
            for (String extracted : extractCandidateGenesFromText(combinedText)) {
                if (seenLower.add(extracted.toLowerCase(Locale.ROOT))) {
                    normalizedGenes.add(extracted);
                }
            }

            paper.getGenes().clear();
            paper.getGenes().addAll(normalizedGenes);
        }
    }

    private List<String> extractCandidateGenesFromText(String text) {
        if (text.isEmpty()) {
            return Collections.emptyList();
        }

        List<String> matches = new ArrayList<>();

        Matcher alphaNumMatcher = ALPHANUMERIC_GENE_PATTERN.matcher(text);
        while (alphaNumMatcher.find()) {
            String token = alphaNumMatcher.group(1);
            if (!NON_GENE_STOPWORDS.contains(token)) {
                matches.add(token);
            }
        }

        Matcher wordMatcher = UPPERCASE_WORD_PATTERN.matcher(text);
        while (wordMatcher.find()) {
            String token = wordMatcher.group(1);
            if (KNOWN_DIGITLESS_GENES.contains(token)) {
                matches.add(token);
            }
        }

        return matches;
    }

    private ArrayList<SearchedPaper> limitResults(List<SearchedPaper> papers, int maxCount) {
        int limit = Math.min(papers.size(), maxCount);
        return new ArrayList<>(papers.subList(0, limit));
    }

    private static String safeString(String value) {
        return value == null ? "" : value;
    }
}
