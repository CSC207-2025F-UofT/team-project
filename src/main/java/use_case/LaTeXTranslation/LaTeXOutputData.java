package use_case.LaTeXTranslation;

public class LaTeXOutputData {
    private final String latexCode;

    public LaTeXOutputData(String code) {
        this.latexCode = code;
    }

    public String getLatexCode() {
        return latexCode;
    }
}
