package use_case.resume.import_resume;

/**
 * Stores the input data for importing a resume.
 */
public class ImportResumeInputData {

  private final String name;
  private final byte[] pdf;

  /**
   * Constructs the input data.
   *
   * @param name the name to give the imported resume
   * @param pdf the bytes of the PDF file being imported
   */
  public ImportResumeInputData(String name, byte[] pdf) {
    this.name = name;
    this.pdf = pdf == null ? new byte[0] : pdf.clone();
  }

  public String getName() {
    return name;
  }

  public byte[] getPdf() {
    return pdf.clone();
  }
}
