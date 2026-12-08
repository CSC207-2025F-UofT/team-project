package view;

import entity.PdfFile;
import interface_adapter.open_pdf.OpenPdfController;
import interface_adapter.open_pdf.OpenPdfViewModel;
import interface_adapter.open_pdf.OpenPdfViewModelListener;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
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
 * The View for opening an uploaded PDF. Double-click a PDF to open it.
 */
public class OpenPdfView extends JPanel implements OpenPdfViewModelListener {
    private final DefaultListModel<PdfFile> pdfs = new DefaultListModel<>();
    private final JList<PdfFile> pdfList = new JList<>(pdfs);
    private OpenPdfController controller;
    private final OpenPdfViewModel viewModel;
    private final Supplier<List<PdfFile>> loadPdfs;

    public OpenPdfView(OpenPdfViewModel viewModel,
                       Supplier<List<PdfFile>> loadPdfs) {
        this.viewModel = viewModel;
        this.loadPdfs = loadPdfs;
        viewModel.addListener(this);
        setLayout(new BorderLayout());
        pdfList.setCellRenderer(new PdfFileCellRenderer());
        add(new JLabel("Double-click a PDF to open it"), BorderLayout.NORTH);
        add(new JScrollPane(pdfList), BorderLayout.CENTER);
        refreshPdfs();
        pdfList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 2) {
                    requestOpen(event);
                }
            }
        });
    }

    private void requestOpen(MouseEvent event) {
        int row = pdfList.locationToIndex(event.getPoint());
        if (row < 0 || !pdfList.getCellBounds(row, row).contains(event.getPoint())) {
            return;
        }
        controller.execute(pdfs.getElementAt(row).getId());
    }

    public void setOpenPdfController(OpenPdfController controller) {
        this.controller = controller;
    }

    @Override
    public void stateChanged() {
        String filePath = viewModel.getState().getFilePath();
        if (filePath.isEmpty()) {
            JOptionPane.showMessageDialog(this, viewModel.getState().getMessage());
            return;
        }
        try {
            Desktop.getDesktop().open(new File(filePath));
        } catch (IOException | UnsupportedOperationException e) {
            JOptionPane.showMessageDialog(this, "Could not open " + viewModel.getState().getFileName() + ".");
        }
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