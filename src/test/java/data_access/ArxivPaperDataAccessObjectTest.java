package data_access;

import entity.SearchedPaper;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArxivPaperDataAccessObjectTest {
    private static final MediaType XML_MEDIA_TYPE = MediaType.get("application/atom+xml; charset=utf-8");

    @Test
    void searchPaperParsesEntriesMetadataAndNormalizesWhitespace() throws Exception {
        List<HttpUrl> requestedUrls = new ArrayList<>();

        String sampleAtomXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + "<feed xmlns=\"http://www.w3.org/2005/Atom\" xmlns:arxiv=\"http://arxiv.org/schemas/atom\">"
                + "  <entry>"
                + "    <id>http://arxiv.org/abs/1603.06430v5</id>"
                + "    <title>Deep Learning\n      in Bioinformatics</title>"
                + "    <summary>  We review deep learning\n      methods for genomics.  </summary>"
                + "    <author><name>Seonwoo Min</name></author>"
                + "    <author><name>Byunghan Lee</name></author>"
                + "    <author><name>Sungroh Yoon</name></author>"
                + "    <arxiv:doi>10.1093/bib/bbw068</arxiv:doi>"
                + "  </entry>"
                + "  <entry>"
                + "    <id>http://arxiv.org/abs/2401.12345v1</id>"
                + "    <title>Single-Cell Gene Regulatory Networks</title>"
                + "    <summary>Preprint studying BRCA1 pathways without a publisher DOI yet.</summary>"
                + "    <author><name>Alice Chen</name></author>"
                + "  </entry>"
                + "</feed>";

        Interceptor mockInterceptor = chain -> {
            Request req = chain.request();
            requestedUrls.add(req.url());
            return xmlResponse(req, 200, sampleAtomXml);
        };

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(mockInterceptor)
                .build();

        ArxivPaperDataAccessObject dao = new ArxivPaperDataAccessObject(client);
        ArrayList<SearchedPaper> papers = dao.searchPaper("  bioinformatics deep learning  ", 2);

        assertEquals(1, requestedUrls.size());
        assertEquals("all:bioinformatics deep learning", requestedUrls.get(0).queryParameter("search_query"));
        assertEquals("0", requestedUrls.get(0).queryParameter("start"));
        assertEquals("2", requestedUrls.get(0).queryParameter("max_results"));

        assertEquals(2, papers.size());

        SearchedPaper first = papers.get(0);
        assertEquals("10.1093/bib/bbw068", first.getDOI());
        assertEquals("Deep Learning in Bioinformatics", first.getTitle());
        assertEquals("Seonwoo Min, Byunghan Lee, Sungroh Yoon", first.getAuthors());
        assertEquals("We review deep learning methods for genomics.", first.getPaperabstract());
        assertEquals("http://arxiv.org/abs/1603.06430v5", first.getLink());
        assertTrue(first.getGenes().isEmpty());

        SearchedPaper second = papers.get(1);
        assertEquals("", second.getDOI());
        assertEquals("Single-Cell Gene Regulatory Networks", second.getTitle());
        assertEquals("Alice Chen", second.getAuthors());
        assertEquals("Preprint studying BRCA1 pathways without a publisher DOI yet.", second.getPaperabstract());
        assertEquals("http://arxiv.org/abs/2401.12345v1", second.getLink());
        assertEquals(List.of("BRCA1"), second.getGenes());
    }

    @Test
    void handlesEmptyFeedGracefully() throws Exception {
        String emptyFeedXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + "<feed xmlns=\"http://www.w3.org/2005/Atom\"></feed>";

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> xmlResponse(chain.request(), 200, emptyFeedXml))
                .build();

        ArxivPaperDataAccessObject dao = new ArxivPaperDataAccessObject(client);
        ArrayList<SearchedPaper> papers = dao.searchPaper("nonexistentqueryxyz", 5);

        assertTrue(papers.isEmpty());
    }

    @Test
    void handlesInvalidInputsAndHttpErrors() throws Exception {
        List<HttpUrl> requestedUrls = new ArrayList<>();
        Interceptor failingInterceptor = chain -> {
            requestedUrls.add(chain.request().url());
            return xmlResponse(chain.request(), 503, "Service Unavailable");
        };

        ArxivPaperDataAccessObject dao = new ArxivPaperDataAccessObject(
                new OkHttpClient.Builder().addInterceptor(failingInterceptor).build());

        assertTrue(dao.searchPaper(null, 5).isEmpty());
        assertTrue(dao.searchPaper("", 5).isEmpty());
        assertTrue(dao.searchPaper("   ", 5).isEmpty());
        assertTrue(dao.searchPaper("BRCA1", 0).isEmpty());
        assertTrue(dao.searchPaper("BRCA1", -3).isEmpty());
        assertTrue(requestedUrls.isEmpty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> dao.searchPaper("BRCA1", 5));
        assertTrue(ex.getMessage().contains("503"));
    }

    private static Response xmlResponse(Request request, int code, String body) {
        return new Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message(code == 200 ? "OK" : "Error")
                .body(ResponseBody.create(body, XML_MEDIA_TYPE))
                .build();
    }
}
