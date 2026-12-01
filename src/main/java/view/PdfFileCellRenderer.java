package view;

import entity.PdfFile;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import java.awt.Component;

/** Shows a PDF in a list by its file name. */
public class PdfFileCellRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value,
                                                  int index, boolean selected, boolean focused) {
        final PdfFile pdf = (PdfFile) value;
        return super.getListCellRendererComponent(list, pdf.getFileName(), index, selected, focused);
    }
}