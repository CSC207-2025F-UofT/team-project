package data_access;

import entity.SearchedPaper;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PubMedDataAccessObjectTest {
    private static final MediaType JSON_MEDIA_TYPE = MediaType.get("application/json; charset=utf-8");

    @Test
    void searchPaperPopulatesMetadataAndTextMinedGenes() throws Exception {
        List<HttpUrl> requestedUrls = new ArrayList<>();

        Interceptor mockInterceptor = chain -> {
            Request req = chain.request();
            HttpUrl url = req.url();
            requestedUrls.add(url);

            if (url.encodedPath().endsWith("/search")) {
                String searchJson = "{"
                        + "\"hitCount\": 2,"
                        + "\"nextCursorMark\": \"AoJ...\","
                        + "\"resultList\": {\"result\": ["
                        + "  {"
                        + "    \"id\": \"37917583\","
                        + "    \"source\": \"MED\","
                        + "    \"pmid\": \"37917583\","
                        + "    \"pmcid\": \"PMC10680139\","
                        + "    \"isOpenAccess\": \"Y\","
                        + "    \"doi\": \"10.1016/j.celrep.2023.113339\","
                        + "    \"title\": \"<i>BRCA1</i> and TP53 interplay in DNA repair\","
                        + "    \"authorString\": \"Smith J, Jones A.\","
                        + "    \"abstractText\": \"<h4>Background</h4>We studied <i>BRCA1</i> &amp; TP53.\""
                        + "  },"
                        + "  {"
                        + "    \"id\": \"28585529\","
                        + "    \"source\": \"MED\","
                        + "    \"pmid\": \"28585529\","
                        + "    \"title\": \"EGFR signaling overview\","
                        +
                        "    \"authorList\": {\"author\": [{\"fullName\": \"Doe Jane\"}, {\"fullName\": \"Lee Kai\"}]},"
                        + "    \"abstractText\": \"EGFR regulates proliferation.\""
                        + "  }"
                        + "]}"
                        + "}";
                return jsonResponse(req, 200, searchJson);
            }

            if (url.encodedPath().endsWith("/annotationsByArticleIds")) {
                String annotationsJson = "["
                        + "  {"
                        + "    \"source\": \"PMC\","
                        + "    \"extId\": \"10680139\","
                        + "    \"pmcid\": \"PMC10680139\","
                        + "    \"annotations\": ["
                        + "      {\"exact\": \"BRCA1\", \"type\": \"Gene_Proteins\"},"
                        + "      {\"exact\": \"brca1\", \"type\": \"Gene_Proteins\"},"
                        + "      {\"exact\": \"TP53\", \"type\": \"Gene_Proteins\"},"
                        + "      {\"exact\": \"breast cancer\", \"type\": \"Diseases\"}"
                        + "    ]"
                        + "  },"
                        + "  {"
                        + "    \"source\": \"MED\","
                        + "    \"extId\": \"28585529\","
                        + "    \"annotations\": ["
                        + "      {\"exact\": \"\", \"type\": \"Gene_Proteins\", \"tags\": [{\"name\": \"EGFR\"}]}"
                        + "    ]"
                        + "  }"
                        + "]";
                return jsonResponse(req, 200, annotationsJson);
            }

            return jsonResponse(req, 404, "{}");
        };

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(mockInterceptor)
                .build();

        PubMedDataAccessObject dao = new PubMedDataAccessObject(client);
        ArrayList<SearchedPaper> papers = dao.searchPaper("BRCA1 TP53", 2);

        assertEquals(2, papers.size());
        assertEquals(2, requestedUrls.size());
        assertEquals("BRCA1 TP53", requestedUrls.get(0).queryParameter("query"));
        assertEquals("core", requestedUrls.get(0).queryParameter("resultType"));
        assertEquals("PMC:PMC10680139,MED:28585529", requestedUrls.get(1).queryParameter("articleIds"));
        assertEquals("Gene_Proteins", requestedUrls.get(1).queryParameter("type"));

        SearchedPaper first = papers.get(0);
        assertEquals("10.1016/j.celrep.2023.113339", first.getDOI());
        assertEquals("BRCA1 and TP53 interplay in DNA repair", first.getTitle());
        assertEquals("Smith J, Jones A.", first.getAuthors());
        assertEquals("Background We studied BRCA1 & TP53.", first.getPaperabstract());
        assertEquals("https://pubmed.ncbi.nlm.nih.gov/37917583/", first.getLink());
        assertEquals(Arrays.asList("BRCA1", "TP53"), first.getGenes());

        SearchedPaper second = papers.get(1);
        assertEquals("", second.getDOI());
        assertEquals("EGFR signaling overview", second.getTitle());
        assertEquals("Doe Jane, Lee Kai", second.getAuthors());
        assertEquals("EGFR regulates proliferation.", second.getPaperabstract());
        assertEquals("https://pubmed.ncbi.nlm.nih.gov/28585529/", second.getLink());
        assertEquals(List.of("EGFR"), second.getGenes());
    }

    @Test
    void batchesAnnotationRequestsInGroupsOfEight() throws Exception {
        List<String> annotationBatches = new ArrayList<>();

        Interceptor mockInterceptor = chain -> {
            Request req = chain.request();
            HttpUrl url = req.url();

            if (url.encodedPath().endsWith("/search")) {
                StringBuilder results = new StringBuilder();
                for (int i = 1; i <= 10; i++) {
                    if (i > 1) {
                        results.append(",");
                    }
                    results.append("{\"id\":\"").append(1000 + i)
                            .append("\",\"source\":\"MED\",\"pmid\":\"").append(1000 + i)
                            .append("\",\"title\":\"Paper ").append(i).append("\"}");
                }
                return jsonResponse(req, 200, "{\"resultList\":{\"result\":[" + results + "]}}");
            }

            annotationBatches.add(url.queryParameter("articleIds"));
            return jsonResponse(req, 200, "[]");
        };

        PubMedDataAccessObject dao = new PubMedDataAccessObject(
                new OkHttpClient.Builder().addInterceptor(mockInterceptor).build());

        ArrayList<SearchedPaper> papers = dao.searchPaper("kinase", 10);
        assertEquals(10, papers.size());
        assertEquals(2, annotationBatches.size());
        assertEquals(8, annotationBatches.get(0).split(",").length);
        assertEquals(2, annotationBatches.get(1).split(",").length);
    }

    @Test
    void handlesInvalidInputsAndSearchErrors() throws Exception {
        Interceptor failingInterceptor = chain -> jsonResponse(chain.request(), 503, "Service Unavailable");
        PubMedDataAccessObject dao = new PubMedDataAccessObject(
                new OkHttpClient.Builder().addInterceptor(failingInterceptor).build());

        assertTrue(dao.searchPaper("", 5).isEmpty());
        assertTrue(dao.searchPaper(null, 5).isEmpty());
        assertTrue(dao.searchPaper("TP53", 0).isEmpty());
        assertThrows(IOException.class, () -> dao.searchPaper("TP53", 5));
    }

    private static Response jsonResponse(Request request, int code, String body) {
        return new Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message(code == 200 ? "OK" : "Error")
                .body(ResponseBody.create(body, JSON_MEDIA_TYPE))
                .build();
    }
}
