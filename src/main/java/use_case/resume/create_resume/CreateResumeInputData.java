package use_case.resume.create_resume;

/**
 * Stores the input data for creating a resume.
 */
public class CreateResumeInputData {

  private final String name;
  private final byte[] pdf;

  /**
   * Constructs the input data.
   *
   * @param name the name of the resume being generated
   * @param pdf the generated PDF bytes
   */
  public CreateResumeInputData(String name, byte[] pdf) {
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