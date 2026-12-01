package entity;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchedPaperTest {

    @Test
    void createPaperConvertsFieldsAndRespectsPaperInvariants() {
        SearchedPaper searched = new SearchedPaper(
                "10.1093/bib/bbw068",
                "  Deep Learning in Bioinformatics  ",
                "Seonwoo Min, Byunghan Lee,  Sungroh Yoon ",
                "Abstract text.",
                new ArrayList<>(Arrays.asList("BRCA1", "  TP53 ", "")),
                "http://arxiv.org/abs/1603.06430v5");

        Paper persistent = searched.createPaper();

        assertEquals("Deep Learning in Bioinformatics", persistent.getTitle());
        assertEquals(Arrays.asList("Seonwoo Min", "Byunghan Lee", "Sungroh Yoon"), persistent.getAuthors());
        assertEquals("http://arxiv.org/abs/1603.06430v5", persistent.getUrl());
        assertEquals(Arrays.asList("BRCA1", "TP53"), persistent.getGenes());
    }

    @Test
    void createPaperFallsBackToDoiUrlAndDefaultTitleWhenMissing() {
        SearchedPaper minimal = new SearchedPaper(
                "10.1038/s41586-024-00001",
                "   ",
                "",
                "",
                null,
                "");

        Paper persistent = minimal.createPaper();

        assertEquals("(Untitled Paper)", persistent.getTitle());
        assertTrue(persistent.getAuthors().isEmpty());
        assertEquals("https://doi.org/10.1038/s41586-024-00001", persistent.getUrl());
        assertTrue(persistent.getGenes().isEmpty());
    }
}
