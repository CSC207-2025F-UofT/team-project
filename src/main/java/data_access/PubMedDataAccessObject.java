package data_access;

import entity.SearchedPaper;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Concrete Template Method subclass for searching biomedical papers via the Europe PMC REST API
 * and enriching them via the Europe PMC Annotations API hook.
 */
public class PubMedDataAccessObject extends AbstractPaperDataAccessObject {
    public static final String DEFAULT_SEARCH_API_URL =
            "https://www.ebi.ac.uk/europepmc/webservices/rest/search";
    public static final String DEFAULT_ANNOTATIONS_API_URL =
            "https://www.ebi.ac.uk/europepmc/annotations_api/annotationsByArticleIds";

    private static final int MAX_PAGE_SIZE = 1000;
    private static final int ANNOTATION_BATCH_SIZE = 8;
    private static final String GENE_ANNOTATION_TYPE = "Gene_Proteins";

    private final String searchApiUrl;
    private final String annotationsApiUrl;
    private final ThreadLocal<Map<SearchedPaper, ArticleLookupMetadata>> pendingLookups =
            ThreadLocal.withInitial(IdentityHashMap::new);

    public PubMedDataAccessObject() {
        this(new OkHttpClient(), DEFAULT_SEARCH_API_URL, DEFAULT_ANNOTATIONS_API_URL);
    }

    public PubMedDataAccessObject(OkHttpClient okHttpClient) {
        this(okHttpClient, DEFAULT_SEARCH_API_URL, DEFAULT_ANNOTATIONS_API_URL);
    }

    public PubMedDataAccessObject(OkHttpClient okHttpClient, String searchApiUrl, String annotationsApiUrl) {
        super(okHttpClient);
        this.searchApiUrl = searchApiUrl;
        this.annotationsApiUrl = annotationsApiUrl;
    }

    @Override
    protected List<SearchedPaper> fetchRawPapers(String cleanQuery, int maxCount) throws IOException {
        Map<SearchedPaper, ArticleLookupMetadata> lookupMap = pendingLookups.get();
        lookupMap.clear();

        List<SearchedPaper> papers = new ArrayList<>();
        String cursorMark = "*";

        while (papers.size() < maxCount) {
            int pageSize = Math.min(maxCount - papers.size(), MAX_PAGE_SIZE);
            HttpUrl parsedBase = HttpUrl.parse(searchApiUrl);
            if (parsedBase == null) {
                throw new IllegalArgumentException("Invalid Europe PMC search URL: " + searchApiUrl);
            }

            HttpUrl url = parsedBase.newBuilder()
                    .addQueryParameter("query", cleanQuery)
                    .addQueryParameter("resultType", "core")
                    .addQueryParameter("pageSize", String.valueOf(pageSize))
                    .addQueryParameter("cursorMark", cursorMark)
                    .addQueryParameter("format", "json")
                    .build();

            Request request = new Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .build();

            try (Response response = okHttpClient.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    pendingLookups.remove();
                    throw new IOException("Europe PMC search API failed with code: " + response.code());
                }

                String responseBody = response.body().string();
                JSONObject root = new JSONObject(responseBody);
                JSONObject resultList = root.optJSONObject("resultList");
                JSONArray results = resultList != null ? resultList.optJSONArray("result") : null;
                if (results == null || results.isEmpty()) {
                    break;
                }

                for (int i = 0; i < results.length() && papers.size() < maxCount; i++) {
                    JSONObject item = results.optJSONObject(i);
                    if (item != null) {
                        ParsedPaper parsed = parsePaperItem(item);
                        papers.add(parsed.paper);
                        lookupMap.put(parsed.paper, parsed.lookupMetadata);
                    }
                }

                String nextCursorMark = root.optString("nextCursorMark", "");
                if (nextCursorMark.isEmpty() || nextCursorMark.equals(cursorMark)) {
                    break;
                }
                cursorMark = nextCursorMark;
            }
        }

        if (papers.isEmpty()) {
            pendingLookups.remove();
        }
        return papers;
    }

    @Override
    protected void enrichWithSourceAnnotations(List<SearchedPaper> papers) throws IOException {
        Map<SearchedPaper, ArticleLookupMetadata> lookupMap = pendingLookups.get();
        try {
            if (papers.isEmpty() || lookupMap.isEmpty()) {
                return;
            }

            Map<String, List<SearchedPaper>> keyToPapers = new HashMap<>();
            List<String> orderedArticleIds = new ArrayList<>();
            Set<String> seenPrimaryIds = new LinkedHashSet<>();

            for (SearchedPaper paper : papers) {
                ArticleLookupMetadata meta = lookupMap.get(paper);
                if (meta == null) {
                    continue;
                }
                for (String key : meta.lookupKeys) {
                    keyToPapers.computeIfAbsent(key, k -> new ArrayList<>()).add(paper);
                }
                if (!meta.primaryAnnotationId.isEmpty() && seenPrimaryIds.add(meta.primaryAnnotationId)) {
                    orderedArticleIds.add(meta.primaryAnnotationId);
                }
            }

            for (int start = 0; start < orderedArticleIds.size(); start += ANNOTATION_BATCH_SIZE) {
                int end = Math.min(start + ANNOTATION_BATCH_SIZE, orderedArticleIds.size());
                List<String> batch = orderedArticleIds.subList(start, end);
                fetchAnnotationBatch(batch, keyToPapers);
            }
        } finally {
            pendingLookups.remove();
        }
    }

    private ParsedPaper parsePaperItem(JSONObject item) {
        String doi = item.optString("doi", "").trim();
        String title = cleanText(item.optString("title", ""));
        String authors = extractAuthors(item);
        String paperAbstract = cleanText(item.optString("abstractText", ""));
        String link = buildPaperLink(item, doi);

        String source = item.optString("source", "").trim();
        String id = item.optString("id", "").trim();
        String pmid = item.optString("pmid", "").trim();
        String pmcid = normalizePmcId(item.optString("pmcid", "").trim());
        boolean openAccessOrInEpmc = "Y".equalsIgnoreCase(item.optString("isOpenAccess", ""))
                || "Y".equalsIgnoreCase(item.optString("inEPMC", ""));

        String primaryAnnotationId = "";
        if (!pmcid.isEmpty() && openAccessOrInEpmc) {
            primaryAnnotationId = "PMC:" + pmcid;
        } else if (!source.isEmpty() && !id.isEmpty()) {
            primaryAnnotationId = source + ":" + ("PMC".equalsIgnoreCase(source) ? normalizePmcId(id) : id);
        } else if (!pmid.isEmpty()) {
            primaryAnnotationId = "MED:" + pmid;
        } else if (!pmcid.isEmpty()) {
            primaryAnnotationId = "PMC:" + pmcid;
        }

        Set<String> lookupKeys = new LinkedHashSet<>();
        if (!primaryAnnotationId.isEmpty()) {
            lookupKeys.add(primaryAnnotationId.toUpperCase(Locale.ROOT));
        }
        if (!source.isEmpty() && !id.isEmpty()) {
            lookupKeys.add((source + ":" + id).toUpperCase(Locale.ROOT));
        }
        if (!pmid.isEmpty()) {
            lookupKeys.add(("MED:" + pmid).toUpperCase(Locale.ROOT));
        }
        if (!pmcid.isEmpty()) {
            lookupKeys.add(("PMC:" + pmcid).toUpperCase(Locale.ROOT));
            if (pmcid.startsWith("PMC")) {
                lookupKeys.add(("PMC:" + pmcid.substring(3)).toUpperCase(Locale.ROOT));
            }
        }

        SearchedPaper paper = new SearchedPaper(doi, title, authors, paperAbstract, new ArrayList<>(), link);
        ArticleLookupMetadata metadata = new ArticleLookupMetadata(primaryAnnotationId, lookupKeys);
        return new ParsedPaper(paper, metadata);
    }

    private void fetchAnnotationBatch(List<String> articleIds, Map<String, List<SearchedPaper>> keyToPapers)
            throws IOException {
        HttpUrl parsedBase = HttpUrl.parse(annotationsApiUrl);
        if (parsedBase == null) {
            throw new IllegalArgumentException("Invalid Europe PMC annotations URL: " + annotationsApiUrl);
        }

        HttpUrl url = parsedBase.newBuilder()
                .addQueryParameter("articleIds", String.join(",", articleIds))
                .addQueryParameter("type", GENE_ANNOTATION_TYPE)
                .addQueryParameter("format", "JSON")
                .build();

        Request request = new Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .build();

        try (Response response = okHttpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                return;
            }

            String body = response.body().string().trim();
            if (body.isEmpty()) {
                return;
            }

            JSONArray articlesArray = extractAnnotationsArticlesArray(body);
            if (articlesArray == null) {
                return;
            }

            for (int i = 0; i < articlesArray.length(); i++) {
                JSONObject articleObj = articlesArray.optJSONObject(i);
                if (articleObj == null) {
                    continue;
                }

                Set<SearchedPaper> matchedPapers = matchPapers(articleObj, keyToPapers);
                if (matchedPapers.isEmpty()) {
                    continue;
                }

                List<String> extractedGenes = extractGenesFromArticleObject(articleObj);
                for (SearchedPaper paper : matchedPapers) {
                    paper.getGenes().addAll(extractedGenes);
                }
            }
        }
    }

    private JSONArray extractAnnotationsArticlesArray(String body) {
        if (body.startsWith("[")) {
            return new JSONArray(body);
        }
        if (body.startsWith("{")) {
            JSONObject obj = new JSONObject(body);
            if (obj.has("annotationsList")) {
                return obj.optJSONArray("annotationsList");
            }
            if (obj.has("articles")) {
                return obj.optJSONArray("articles");
            }
        }
        return null;
    }

    private Set<SearchedPaper> matchPapers(JSONObject articleObj, Map<String, List<SearchedPaper>> keyToPapers) {
        Set<SearchedPaper> matched = new LinkedHashSet<>();
        String source = articleObj.optString("source", "").trim();
        String extId = articleObj.optString("extId", articleObj.optString("externalId", "")).trim();
        String pmcid = normalizePmcId(articleObj.optString("pmcid", "").trim());

        List<String> candidateKeys = new ArrayList<>();
        if (!source.isEmpty() && !extId.isEmpty()) {
            candidateKeys.add((source + ":" + extId).toUpperCase(Locale.ROOT));
            if ("PMC".equalsIgnoreCase(source)) {
                candidateKeys.add(("PMC:" + normalizePmcId(extId)).toUpperCase(Locale.ROOT));
            }
        }
        if (!pmcid.isEmpty()) {
            candidateKeys.add(("PMC:" + pmcid).toUpperCase(Locale.ROOT));
        }

        for (String key : candidateKeys) {
            List<SearchedPaper> found = keyToPapers.get(key);
            if (found != null) {
                matched.addAll(found);
            }
        }
        return matched;
    }

    private List<String> extractGenesFromArticleObject(JSONObject articleObj) {
        List<String> genes = new ArrayList<>();
        JSONArray annotations = articleObj.optJSONArray("annotations");
        if (annotations == null) {
            return genes;
        }

        for (int i = 0; i < annotations.length(); i++) {
            JSONObject ann = annotations.optJSONObject(i);
            if (ann == null) {
                continue;
            }

            String type = ann.optString("type", "").trim();
            if (!type.isEmpty() && !isGeneOrProteinType(type)) {
                continue;
            }

            String geneName = cleanText(ann.optString("exact", ""));
            if (geneName.isEmpty()) {
                geneName = extractTagNameFallback(ann.optJSONArray("tags"));
            }
            if (!geneName.isEmpty()) {
                genes.add(geneName);
            }
        }
        return genes;
    }

    private boolean isGeneOrProteinType(String type) {
        String lower = type.toLowerCase(Locale.ROOT);
        return lower.contains("gene") || lower.contains("protein");
    }

    private String extractTagNameFallback(JSONArray tags) {
        if (tags == null || tags.isEmpty()) {
            return "";
        }
        Object first = tags.opt(0);
        if (first instanceof JSONObject) {
            return cleanText(((JSONObject) first).optString("name", ""));
        }
        if (first instanceof String) {
            return cleanText((String) first);
        }
        return "";
    }

    private static String extractAuthors(JSONObject item) {
        String authorString = item.optString("authorString", "").trim();
        if (!authorString.isEmpty()) {
            return authorString;
        }

        JSONObject authorListObj = item.optJSONObject("authorList");
        JSONArray authors = authorListObj != null ? authorListObj.optJSONArray("author") : null;
        if (authors == null || authors.isEmpty()) {
            return "";
        }

        List<String> names = new ArrayList<>();
        for (int i = 0; i < authors.length(); i++) {
            JSONObject author = authors.optJSONObject(i);
            if (author == null) {
                continue;
            }
            String fullName = author.optString("fullName", "").trim();
            if (fullName.isEmpty()) {
                String firstName = author.optString("firstName", "").trim();
                String lastName = author.optString("lastName", "").trim();
                fullName = (firstName + " " + lastName).trim();
            }
            if (!fullName.isEmpty()) {
                names.add(fullName);
            }
        }
        return String.join(", ", names);
    }

    private static String buildPaperLink(JSONObject item, String doi) {
        String pmid = item.optString("pmid", "").trim();
        if (!pmid.isEmpty()) {
            return "https://pubmed.ncbi.nlm.nih.gov/" + pmid + "/";
        }

        String pmcid = normalizePmcId(item.optString("pmcid", "").trim());
        if (!pmcid.isEmpty()) {
            return "https://europepmc.org/article/PMC/" + pmcid;
        }

        String source = item.optString("source", "").trim();
        String id = item.optString("id", "").trim();
        if (!source.isEmpty() && !id.isEmpty()) {
            return "https://europepmc.org/article/" + source + "/" + id;
        }

        if (!doi.isEmpty()) {
            return "https://doi.org/" + doi;
        }

        JSONObject fullTextUrlList = item.optJSONObject("fullTextUrlList");
        JSONArray fullTextUrls = fullTextUrlList != null ? fullTextUrlList.optJSONArray("fullTextUrl") : null;
        if (fullTextUrls != null && !fullTextUrls.isEmpty()) {
            JSONObject firstUrlObj = fullTextUrls.optJSONObject(0);
            if (firstUrlObj != null) {
                return firstUrlObj.optString("url", "").trim();
            }
        }

        return "";
    }

    private static String normalizePmcId(String pmcid) {
        if (pmcid.isEmpty()) {
            return "";
        }
        if (pmcid.toUpperCase(Locale.ROOT).startsWith("PMC")) {
            return "PMC" + pmcid.substring(3);
        }
        return "PMC" + pmcid;
    }

    private static String cleanText(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        String withoutTags = raw.replaceAll("<[^>]+>", " ");
        String unescaped = withoutTags
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&apos;", "'")
                .replace("&amp;", "&");
        return unescaped.replaceAll("\\s+", " ").trim();
    }

    private static final class ArticleLookupMetadata {
        private final String primaryAnnotationId;
        private final Set<String> lookupKeys;

        private ArticleLookupMetadata(String primaryAnnotationId, Set<String> lookupKeys) {
            this.primaryAnnotationId = primaryAnnotationId;
            this.lookupKeys = lookupKeys;
        }
    }

    private static final class ParsedPaper {
        private final SearchedPaper paper;
        private final ArticleLookupMetadata lookupMetadata;

        private ParsedPaper(SearchedPaper paper, ArticleLookupMetadata lookupMetadata) {
            this.paper = paper;
            this.lookupMetadata = lookupMetadata;
        }
    }

    public static void main(String[] args) throws Exception {
        PubMedDataAccessObject dao = new PubMedDataAccessObject();
        ArrayList<SearchedPaper> papers = dao.searchPaper("BRCA1", 3);
        for (SearchedPaper paper : papers) {
            System.out.println("Title: " + paper.getTitle());
            System.out.println("DOI: " + paper.getDOI());
            System.out.println("Authors: " + paper.getAuthors());
            System.out.println("Link: " + paper.getLink());
            System.out.println("Genes: " + paper.getGenes());
            System.out.println("---");
        }
    }
}
