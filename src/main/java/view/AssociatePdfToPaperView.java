package view;

import entity.PdfFile;
import interface_adapter.associate_pdf_to_paper.AssociatePdfToPaperController;
import interface_adapter.associate_pdf_to_paper.AssociatePdfToPaperViewModel;
import interface_adapter.associate_pdf_to_paper.AssociatePdfToPaperViewModelListener;
import interface_adapter.open_pdf.OpenPdfController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * The View for attaching an uploaded PDF to a saved paper.
 * Also shows which PDF each paper has, and opens a paper's PDF (story 4.2).
 */
public class AssociatePdfToPaperView extends JPanel implements AssociatePdfToPaperViewModelListener {
    /**
     * Background for saved papers that have a PDF attached.
     */
    private static final Color HAS_PDF_GREEN = new Color(220, 245, 220);

    private final DefaultListModel<String> papers = new DefaultListModel<>();
    private final JList<String> paperList = new JList<>(papers);
    private final DefaultListModel<PdfFile> pdfs = new DefaultListModel<>();
    private final JList<PdfFile> pdfList = new JList<>(pdfs);
    private final JButton attachButton = new JButton("Attach selected PDF to selected paper");
    private final JButton openButton = new JButton("Open selected paper's PDF");
    private AssociatePdfToPaperController controller;
    private OpenPdfController openPdfController;
    private final AssociatePdfToPaperViewModel viewModel;
    private final Supplier<List<String>> loadSavedUrls;
    private final Supplier<List<PdfFile>> loadPdfs;
    private Function<String, String> pdfIdForPaper = paperUrl -> null;

    public AssociatePdfToPaperView(AssociatePdfToPaperViewModel viewModel,
                                   Supplier<List<String>> loadSavedUrls,
                                   Supplier<List<PdfFile>> loadPdfs) {
        this.viewModel = viewModel;
        this.loadSavedUrls = loadSavedUrls;
        this.loadPdfs = loadPdfs;
        viewModel.addListener(this);
        setLayout(new BorderLayout());
        pdfList.setCellRenderer(new PdfFileCellRenderer());
        paperList.setCellRenderer(new PaperCellRenderer());

        JScrollPane paperPane = new JScrollPane(paperList);
        paperPane.setBorder(BorderFactory.createTitledBorder("Saved papers"));
        JScrollPane pdfPane = new JScrollPane(pdfList);
        pdfPane.setBorder(BorderFactory.createTitledBorder("Uploaded PDFs"));
        JPanel lists = new JPanel(new GridLayout(1, 2));
        lists.add(paperPane);
        lists.add(pdfPane);

        JPanel buttons = new JPanel(new GridLayout(1, 2));
        buttons.add(attachButton);
        buttons.add(openButton);

        add(lists, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        attachButton.addActionListener(event -> requestAttach());
        openButton.addActionListener(event -> requestOpenPaperPdf());
        // The open button can only be clicked when the selected paper has a PDF.
        paperList.addListSelectionListener(event -> updateOpenButton());
        refreshLists();
    }

    private void requestAttach() {
        String url = paperList.getSelectedValue();
        PdfFile pdf = pdfList.getSelectedValue();
        if (url == null || pdf == null) {
            JOptionPane.showMessageDialog(this, "Select a paper and a PDF first.");
            return;
        }

        if (controller.willReplacePdf(url, pdf.getId())) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "This paper already has a PDF. Replace it with " + pdf.getFileName() + "?",
                    "Replace PDF", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        controller.execute(url, pdf.getId());
    }

    private void requestOpenPaperPdf() {
        String url = paperList.getSelectedValue();
        String pdfId = url == null ? null : pdfIdForPaper.apply(url);
        if (pdfId != null) {
            openPdfController.execute(pdfId);
        }
    }

    /**
     * Enables "Open selected paper's PDF" only when the selected paper has a PDF attached.
     */
    private void updateOpenButton() {
        String url = paperList.getSelectedValue();
        openButton.setEnabled(url != null && pdfIdForPaper.apply(url) != null);
    }

    public void setAssociatePdfToPaperController(AssociatePdfToPaperController controller) {
        this.controller = controller;
    }

    /**
     * Lets the "Open selected paper's PDF" button run the OpenPdf use case.
     */
    public void setOpenPdfController(OpenPdfController openPdfController) {
        this.openPdfController = openPdfController;
    }

    /**
     * Shows the links between papers and PDFs in both lists.
     *
     * @param paperUrlForPdf gives the url of the paper a PDF is attached to, or null
     * @param pdfIdForPaper  gives the id of the PDF attached to a paper, or null
     */
    public void showAttachments(Function<String, String> paperUrlForPdf,
                                Function<String, String> pdfIdForPaper) {
        this.pdfIdForPaper = pdfIdForPaper;
        pdfList.setCellRenderer(new PdfFileCellRenderer(paperUrlForPdf));
        refreshLists();
    }

    @Override
    public void stateChanged() {
        refreshLists();
        JOptionPane.showMessageDialog(this, viewModel.getState().getMessage());
    }

    public void refreshLists() {
        papers.clear();
        loadSavedUrls.get().forEach(papers::addElement);
        pdfs.clear();
        loadPdfs.get().forEach(pdfs::addElement);
        updateOpenButton();
    }

    /**
     * Shows a saved paper's url, plus the name of its PDF if it has one, on a faint green background.
     */
    private final class PaperCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                                                      int index, boolean selected, boolean focused) {
            String url = (String) value;
            String pdfId = pdfIdForPaper.apply(url);
            String text = pdfId == null ? url : url + "   [PDF: " + pdfFileName(pdfId) + "]";
            Component cell = super.getListCellRendererComponent(list, text, index, selected, focused);
            if (pdfId != null && !selected) {
                cell.setBackground(HAS_PDF_GREEN);
            }
            return cell;
        }
    }

    private String pdfFileName(String pdfId) {
        for (int i = 0; i < pdfs.size(); i++) {
            if (pdfs.get(i).getId().equals(pdfId)) {
                return pdfs.get(i).getFileName();
            }
        }
        return "attached";
    }
}