package view;

import entity.PdfFile;
import interface_adapter.associate_pdf_to_paper.AssociatePdfToPaperController;
import interface_adapter.associate_pdf_to_paper.AssociatePdfToPaperViewModel;
import interface_adapter.associate_pdf_to_paper.AssociatePdfToPaperViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Supplier;

/** The View for attaching an uploaded PDF to a saved paper. */
public class AssociatePdfToPaperView extends JPanel implements AssociatePdfToPaperViewModelListener {
    private final DefaultListModel<String> papers = new DefaultListModel<>();
    private final JList<String> paperList = new JList<>(papers);
    private final DefaultListModel<PdfFile> pdfs = new DefaultListModel<>();
    private final JList<PdfFile> pdfList = new JList<>(pdfs);
    private final JButton attachButton = new JButton("Attach selected PDF to selected paper");
    private AssociatePdfToPaperController controller;
    private final AssociatePdfToPaperViewModel viewModel;
    private final Supplier<List<String>> loadSavedUrls;
    private final Supplier<List<PdfFile>> loadPdfs;

    public AssociatePdfToPaperView(AssociatePdfToPaperViewModel viewModel,
                                   Supplier<List<String>> loadSavedUrls,
                                   Supplier<List<PdfFile>> loadPdfs) {
        this.viewModel = viewModel;
        this.loadSavedUrls = loadSavedUrls;
        this.loadPdfs = loadPdfs;
        viewModel.addListener(this);
        setLayout(new BorderLayout());
        pdfList.setCellRenderer(new PdfFileCellRenderer());

        JScrollPane paperPane = new JScrollPane(paperList);
        paperPane.setBorder(BorderFactory.createTitledBorder("Saved papers"));
        JScrollPane pdfPane = new JScrollPane(pdfList);
        pdfPane.setBorder(BorderFactory.createTitledBorder("Uploaded PDFs"));
        JPanel lists = new JPanel(new GridLayout(1, 2));
        lists.add(paperPane);
        lists.add(pdfPane);

        add(lists, BorderLayout.CENTER);
        add(attachButton, BorderLayout.SOUTH);
        attachButton.addActionListener(event -> requestAttach());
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

    public void setAssociatePdfToPaperController(AssociatePdfToPaperController controller) {
        this.controller = controller;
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
    }
}