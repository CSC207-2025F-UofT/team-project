package view;

import entity.PdfFile;
import interface_adapter.delete_pdf.DeletePdfController;
import interface_adapter.delete_pdf.DeletePdfViewModel;
import interface_adapter.delete_pdf.DeletePdfViewModelListener;
import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

/**
 * The View for deleting an uploaded PDF. Double-click a PDF to delete it.
 */
public class DeletePdfView extends JPanel implements DeletePdfViewModelListener {
    private final DefaultListModel<PdfFile> pdfs = new DefaultListModel<>();
    private final JList<PdfFile> pdfList = new JList<>(pdfs);
    private DeletePdfController controller;
    private final DeletePdfViewModel viewModel;
    private final Supplier<List<PdfFile>> loadPdfs;

    public DeletePdfView(DeletePdfViewModel viewModel,
                         Supplier<List<PdfFile>> loadPdfs) {
        this.viewModel = viewModel;
        this.loadPdfs = loadPdfs;
        viewModel.addListener(this);
        setLayout(new BorderLayout());
        pdfList.setCellRenderer(new PdfFileCellRenderer());
        add(new JLabel("Double-click a PDF to delete it"), BorderLayout.NORTH);
        add(new JScrollPane(pdfList), BorderLayout.CENTER);
        refreshPdfs();
        pdfList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 2) {
                    requestDelete(event);
                }
            }
        });
    }

    private void requestDelete(MouseEvent event) {
        int row = pdfList.locationToIndex(event.getPoint());
        if (row < 0 || !pdfList.getCellBounds(row, row).contains(event.getPoint())) {
            return;
        }

        PdfFile pdf = pdfs.getElementAt(row);
        if (!controller.canDelete(pdf.getId())) {
            refreshPdfs();
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this,
                "Delete this PDF?\n" + pdf.getFileName()
                        + "\nIt will be removed from any paper it is attached to.",
                "Delete PDF", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            controller.execute(pdf.getId());
        }
    }

    public void setDeletePdfController(DeletePdfController controller) {
        this.controller = controller;
    }

    @Override
    public void stateChanged() {
        refreshPdfs();
        JOptionPane.showMessageDialog(this, viewModel.getState().getMessage());
    }

    /**
     * Shows each PDF's paper next to its name, e.g. "attention.pdf  →  https://arxiv.org/...".
     */
    public void showAttachedPapers(Function<String, String> paperUrlForPdf) {
        pdfList.setCellRenderer(new PdfFileCellRenderer(paperUrlForPdf));
    }

    public void refreshPdfs() {
        pdfs.clear();
        loadPdfs.get().forEach(pdfs::addElement);
    }
}