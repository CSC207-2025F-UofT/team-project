package data_access;

import entity.SearchedPaper;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

/**
 * Concrete Template Method subclass that fetches preprints from the arXiv Atom XML API.
 */
public class ArxivPaperDataAccessObject extends AbstractPaperDataAccessObject {
    public static final String DEFAULT_API_URL = "https://export.arxiv.org/api/query";

    public ArxivPaperDataAccessObject() {
        super();
    }

    public ArxivPaperDataAccessObject(OkHttpClient okHttpClient) {
        super(okHttpClient);
    }

    @Override
    protected List<SearchedPaper> fetchRawPapers(String cleanQuery, int maxCount) throws Exception {
        HttpUrl parsedBase = HttpUrl.parse(DEFAULT_API_URL);
        if (parsedBase == null) {
            throw new IllegalStateException("Invalid arXiv API URL: " + DEFAULT_API_URL);
        }

        HttpUrl url = parsedBase.newBuilder()
                .addQueryParameter("search_query", "all:" + cleanQuery)
                .addQueryParameter("start", "0")
                .addQueryParameter("max_results", String.valueOf(maxCount))
                .build();

        Request request = new Request.Builder()
                .url(url)
                .build();

        try (Response response = okHttpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new RuntimeException("arXiv API failed with code: " + response.code());
            }
            String xmlBody = response.body().string();
            return parseXml(xmlBody);
        }
    }

    private List<SearchedPaper> parseXml(String xmlBody) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(new InputSource(new StringReader(xmlBody)));

        NodeList entries = doc.getElementsByTagName("entry");
        List<SearchedPaper> searchedPapers = new ArrayList<>();
        for (int i = 0; i < entries.getLength(); i++) {
            Element entry = (Element) entries.item(i);
            String doi = getTagText(entry, "arxiv:doi");
            String title = getTagText(entry, "title");
            String paperAbstract = getTagText(entry, "summary");
            String link = getTagText(entry, "id");

            NodeList authorNodes = entry.getElementsByTagName("author");
            ArrayList<String> authorList = new ArrayList<>();
            for (int j = 0; j < authorNodes.getLength(); j++) {
                String authorName = getTagText((Element) authorNodes.item(j), "name");
                if (!authorName.isEmpty()) {
                    authorList.add(authorName);
                }
            }
            String authors = String.join(", ", authorList);
            ArrayList<String> genes = new ArrayList<>();
            SearchedPaper searchedPaper = new SearchedPaper(doi, title, authors, paperAbstract, genes, link);
            searchedPapers.add(searchedPaper);
        }
        return searchedPapers;
    }

    private String getTagText(Element parent, String tagName) {
        NodeList nodes = parent.getElementsByTagName(tagName);
        if (nodes.getLength() == 0) {
            return "";
        }
        return nodes.item(0).getTextContent().replaceAll("\\s+", " ").trim();
    }

    public static void main(String[] args) throws Exception {
        ArrayList<SearchedPaper> searchedPapers =
                new ArxivPaperDataAccessObject().searchPaper("BRCA1 bioinformatics", 2);
        for (SearchedPaper searchedPaper : searchedPapers) {
            System.out.println("Title: " + searchedPaper.getTitle());
            System.out.println("Authors: " + searchedPaper.getAuthors());
            System.out.println("Link: " + searchedPaper.getLink());
            System.out.println("Genes: " + searchedPaper.getGenes());
            System.out.println("---");
        }
    }
}
