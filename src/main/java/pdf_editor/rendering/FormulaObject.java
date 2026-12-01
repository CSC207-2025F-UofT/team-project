package pdf_editor.rendering;

/** An inline object made from LaTeX the user can edit (double-click): inline and display formulas. */
public interface FormulaObject extends InlineObject {
    String latex();

    /** The same kind of formula with other LaTeX. */
    FormulaObject withLatex(String latex);
}
