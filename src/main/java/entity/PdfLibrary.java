package entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One user's uploaded PDFs and which saved paper each one is attached to.
 * Papers are identified by their URL, the same way PaperLibrary does it.
 */
public class PdfLibrary {

    private final Map<String, PdfFile> pdfs;        // pdf id -> PDF
    private final Map<String, String> pdfByPaperUrl; // paper url -> pdf id

    public PdfLibrary() {
        this.pdfs = new LinkedHashMap<>();
        this.pdfByPaperUrl = new HashMap<>();
    }

    public boolean addPdf(PdfFile pdf) {
        if (pdfs.containsKey(pdf.getId())) {
            return false;
        }
        pdfs.put(pdf.getId(), pdf);
        return true;
    }

    /**
     * Removes the PDF and detaches it from its paper. The paper stays saved.
     */
    public boolean removePdf(String pdfId) {
        if (pdfs.remove(pdfId) == null) {
            return false;
        }
        pdfByPaperUrl.values().removeIf(pdfId::equals);
        return true;
    }

    public boolean containsPdf(String pdfId) {
        return pdfs.containsKey(pdfId);
    }

    public PdfFile getPdf(String pdfId) {
        return pdfs.get(pdfId);
    }

    public List<PdfFile> getPdfs() {
        return new ArrayList<>(pdfs.values());
    }

    /**
     * Attaches the PDF to the paper. A paper has at most one PDF, so this replaces
     * any PDF already on it, and a PDF moves off any other paper it was on.
     */
    public boolean attachToPaper(String paperUrl, String pdfId) {
        if (!pdfs.containsKey(pdfId)) {
            return false;
        }
        pdfByPaperUrl.values().removeIf(pdfId::equals);
        pdfByPaperUrl.put(paperUrl, pdfId);
        return true;
    }

    public boolean hasPdfForPaper(String paperUrl) {
        return pdfByPaperUrl.containsKey(paperUrl);
    }

    /**
     * Returns the id of the PDF attached to this paper, or null.
     */
    public String getPdfIdForPaper(String paperUrl) {
        return pdfByPaperUrl.get(paperUrl);
    }

    /**
     * Returns the url of the paper this PDF is attached to, or null.
     */
    public String getPaperUrlForPdf(String pdfId) {
        for (Map.Entry<String, String> entry : pdfByPaperUrl.entrySet()) {
            if (entry.getValue().equals(pdfId)) {
                return entry.getKey();
            }
        }
        return null;
    }
}
