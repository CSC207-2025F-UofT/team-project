package app;

import data_access.PdfBoxDocumentSource;
import data_access.SqliteAnnotationDAO;
import data_access.SqliteDocumentDAO;
import database.DatabaseManager;
import interface_adapter.add_annotation.AddAnnotationController;
import interface_adapter.add_annotation.AddAnnotationPresenter;
import interface_adapter.add_annotation.AddAnnotationViewModel;
import interface_adapter.delete_annotation.DeleteAnnotationController;
import interface_adapter.delete_annotation.DeleteAnnotationPresenter;
import interface_adapter.delete_annotation.DeleteAnnotationViewModel;
import interface_adapter.import_pdf.ImportPdfController;
import interface_adapter.import_pdf.ImportPdfPresenter;
import interface_adapter.import_pdf.ImportPdfViewModel;
import interface_adapter.load_annotations.LoadAnnotationsController;
import interface_adapter.load_annotations.LoadAnnotationsPresenter;
import interface_adapter.load_annotations.LoadAnnotationsViewModel;
import interface_adapter.navigate_page.NavigatePageController;
import interface_adapter.navigate_page.NavigatePagePresenter;
import interface_adapter.navigate_page.NavigatePageViewModel;
import interface_adapter.select_text.SelectTextController;
import interface_adapter.select_text.SelectTextPresenter;
import interface_adapter.select_text.SelectTextViewModel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import use_case.add_annotation.AddAnnotationInteractor;
import use_case.delete_annotation.DeleteAnnotationInteractor;
import use_case.import_pdf.ImportPdfInteractor;
import use_case.load_annotations.LoadAnnotationsInteractor;
import use_case.navigate_page.NavigatePageInteractor;
import use_case.select_text.SelectTextInteractor;
import view.MainFrame;
import view.UiStyle;

/** Composition root: all concrete dependencies are wired here. */
public final class Main {
  private Main() { }

  /**
   * Starts the application and wires its dependencies.
   *
   * @param args command-line arguments
   */
  public static void main(final String[] args) {
        UiStyle.install();
    SwingUtilities.invokeLater(
        () -> {
          try {
            final Path databaseDirectory =
                Paths.get(System.getProperty("user.home"), ".pdfnotes");
            Files.createDirectories(databaseDirectory);
            final DatabaseManager database =
                new DatabaseManager(databaseDirectory.resolve("app.db").toString());
            database.initSchema();

            // One PDFBox adapter serves import, navigation and text selection, so the
            // open document is parsed once and shared.
            final PdfBoxDocumentSource pdfSource = new PdfBoxDocumentSource();

            final SqliteAnnotationDAO annotationDAO = new SqliteAnnotationDAO(database);
            final AddAnnotationViewModel annotationViewModel = new AddAnnotationViewModel();
            final AddAnnotationController annotationController =
                new AddAnnotationController(
                    new AddAnnotationInteractor(
                        annotationDAO,
                        new AddAnnotationPresenter(annotationViewModel)));
            final LoadAnnotationsViewModel loadAnnotationsViewModel =
                new LoadAnnotationsViewModel();
            final LoadAnnotationsController loadAnnotationsController =
                new LoadAnnotationsController(
                    new LoadAnnotationsInteractor(
                        annotationDAO, new LoadAnnotationsPresenter(loadAnnotationsViewModel)));

            final DeleteAnnotationViewModel deleteAnnotationViewModel =
                new DeleteAnnotationViewModel();
            final DeleteAnnotationController deleteAnnotationController =
                new DeleteAnnotationController(
                    new DeleteAnnotationInteractor(
                        annotationDAO, new DeleteAnnotationPresenter(deleteAnnotationViewModel)));

            final ImportPdfViewModel importViewModel = new ImportPdfViewModel();
            final SqliteDocumentDAO documentDAO = new SqliteDocumentDAO(database);
            final ImportPdfController importController =
                new ImportPdfController(
                    new ImportPdfInteractor(
                        documentDAO,
                        pdfSource,
                        new ImportPdfPresenter(importViewModel)));

            final NavigatePageViewModel navigateViewModel = new NavigatePageViewModel();
            final NavigatePageController navigateController =
                new NavigatePageController(
                    new NavigatePageInteractor(
                        pdfSource, new NavigatePagePresenter(navigateViewModel)));

            final SelectTextViewModel selectTextViewModel = new SelectTextViewModel();
            final SelectTextController selectTextController =
                new SelectTextController(
                    new SelectTextInteractor(
                        pdfSource, new SelectTextPresenter(selectTextViewModel)));

            new MainFrame(
                    annotationController,
                    annotationViewModel,
                    importController,
                    importViewModel,
                    navigateController,
                    navigateViewModel,
                    selectTextController,
                    selectTextViewModel,
                    documentDAO.findAll(),
                    loadAnnotationsController,
                    loadAnnotationsViewModel,
                    deleteAnnotationController,
                    deleteAnnotationViewModel)
                .setVisible(true);
          } catch (Exception exception) {
            JOptionPane.showMessageDialog(
                null,
                "Could not start: " + exception.getMessage(),
                "Startup error",
                JOptionPane.ERROR_MESSAGE);
          }
        });
  }
}
