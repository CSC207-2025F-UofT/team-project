package view;

import entity.PdfFile;
import interface_adapter.upload_pdf.UploadPdfController;
import interface_adapter.upload_pdf.UploadPdfViewModel;
import interface_adapter.upload_pdf.UploadPdfViewModelListener;
import java.awt.BorderLayout;
import java.io.File;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * The View for uploading a PDF. Lists the PDFs uploaded so far.
 */
public class UploadPdfView extends JPanel implements UploadPdfViewModelListener {
    private final DefaultListModel<PdfFile> pdfs = new DefaultListModel<>();
    private final JList<PdfFile> pdfList = new JList<>(pdfs);
    private final JButton uploadButton = new JButton("Upload PDF...");
    private UploadPdfController controller;
    private final UploadPdfViewModel viewModel;
    private final Supplier<List<PdfFile>> loadPdfs;

    public UploadPdfView(UploadPdfViewModel viewModel,
                         Supplier<List<PdfFile>> loadPdfs) {
        this.viewModel = viewModel;
        this.loadPdfs = loadPdfs;
        viewModel.addListener(this);
        setLayout(new BorderLayout());
        pdfList.setCellRenderer(new PdfFileCellRenderer());
        add(uploadButton, BorderLayout.NORTH);
        add(new JScrollPane(pdfList), BorderLayout.CENTER);
        uploadButton.addActionListener(event -> requestUpload());
        refreshPdfs();
    }

    private void requestUpload() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("PDF files", "pdf"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            controller.execute(file.getName(), file.length(), file.getAbsolutePath());
        }
    }

    public void setUploadPdfController(UploadPdfController controller) {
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