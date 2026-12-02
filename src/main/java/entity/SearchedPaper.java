package entity;

import java.util.ArrayList;
import java.util.List;

public class SearchedPaper {
    private String DOI;
    private String title;
    private String authors;
    private String paperabstract;
    private ArrayList<String> genes;
    private String link;

    public SearchedPaper(
            String DOI,
            String title,
            String authors,
            String paperabstract,
            ArrayList<String> genes,
            String link) {
        this.DOI = DOI;
        this.title = title;
        this.authors = authors;
        this.paperabstract = paperabstract;
        this.genes = genes;
        this.link = link;
    }

    public String getDOI() {
        return DOI;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthors() {
        return authors;
    }

    public String getPaperabstract() {
        return paperabstract;
    }

    public ArrayList<String> getGenes() {
        return genes;
    }

    public String getLink() {
        return link;
    }

    /**
     * Converts this transient search result into a persistent {@link Paper} domain entity.
     */
    public Paper createPaper() {
        String resolvedTitle = (title == null || title.trim().isEmpty())
                ? "(Untitled Paper)"
                : title.trim();

        List<String> authorList = new ArrayList<>();
        if (authors != null && !authors.trim().isEmpty()) {
            for (String part : authors.split(",")) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    authorList.add(trimmed);
                }
            }
        }

        String resolvedUrl = "";
        if (link != null && !link.trim().isEmpty()) {
            resolvedUrl = link.trim();
        } else if (DOI != null && !DOI.trim().isEmpty()) {
            resolvedUrl = "https://doi.org/" + DOI.trim();
        }

        List<String> cleanGenes = new ArrayList<>();
        if (genes != null) {
            for (String gene : genes) {
                if (gene != null && !gene.trim().isEmpty()) {
                    cleanGenes.add(gene.trim());
                }
            }
        }

        return new Paper(resolvedTitle, authorList, resolvedUrl, cleanGenes);
    }
}
