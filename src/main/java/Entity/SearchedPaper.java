package entity;

import java.util.ArrayList;

public class SearchedPaper {
    private String DOI;
    private String title;
    private String authors;
    private String paperabstract;
    private ArrayList<String> genes;
    private String link;

    public SearchedPaper(String DOI, String title, String authors, String paperabstract, ArrayList<String> genes, String link) {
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

    // TODO: add a createPaper() method after merging teammate's persistant Paper object

}
