package view;

import entity.PdfFile;
import java.awt.Component;
import java.util.function.Function;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;

/**
 * Shows a PDF in a list by its file name, plus the paper it is attached to if it has one:
 * "attention.pdf  →  https://arxiv.org/abs/1706.03762".
 */
public class PdfFileCellRenderer extends DefaultListCellRenderer {
    private final Function<String, String> paperUrlForPdf;

    /**
     * Shows only the file name.
     */
    public PdfFileCellRenderer() {
        this(pdfId -> null);
    }

    /**
     * @param paperUrlForPdf gives the url of the paper a PDF is attached to, or null
     */
    public PdfFileCellRenderer(Function<String, String> paperUrlForPdf) {
        this.paperUrlForPdf = paperUrlForPdf;
    }

    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value,
                                                  int index, boolean selected, boolean focused) {
        final PdfFile pdf = (PdfFile) value;
        String text = pdf.getFileName();
        String paperUrl = paperUrlForPdf.apply(pdf.getId());
        if (paperUrl != null) {
            text = text + "  \u2192  " + paperUrl;
        }
        return super.getListCellRendererComponent(list, text, index, selected, focused);
    }
}