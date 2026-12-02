package use_case.LaTeXTranslation;

import entity.*;


import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class LaTeXInteractor implements LaTeXInputBoundary{
    private LaTeXOutputBoundary presenter;

    @Override
    public void execute(TargetEntity e) {
        throw new IllegalArgumentException("you initiated a abstract class ?!?");
    }

    public void execute(FunctionEntity f) {
        LaTeXOutputData code = new LaTeXOutputData("\\draw[" + styleCode(f.getStyle().getSolid(), f.getStyle().getLineColor(), null) +
                functionOptions(f) + "]" + functionTranslate(f) + ";");
    }

    public void execute(StraightShapeEntity s) {

    }

    public void execute(CurveShapeEntity c) {

    }

    public void execute(LineEntity l) {

    }


    //helper for styleCode, translate rgb data into code string
    private String tikzColor(RGBColor c) {
        return "{rgb,255:red," + c.getRed() + ";green," + c.getGreen() + ";blue," + c.getBlue() + "}";
    }

    //helper of all execute, translate Style data into code string
    private String styleCode(String solid, RGBColor lineColor, RGBColor fillColor) {
        String result = "color=" + tikzColor(lineColor);
        if (fillColor != null) {
            result = result + ", fill=" + tikzColor(fillColor);
        }
        result = result + ", " + solid;
        return result;
    }

    //Second part of forming LaTeX from FE, translate general part of FE
    private String functionOptions(FunctionEntity f) {
        double xMin = f.getXMin();
        double xMax = f.getXMax();
        int samples = Math.max(10, Math.min(1000, (int) Math.ceil(10 * (xMax - xMin))));
        return ", domain=" + xMin + ":" + xMax + ", samples=" + samples + ", smooth, variable=\\x";
    }

    //third part of forming LaTeX from FE, translate function part of FE
    private String functionTranslate(FunctionEntity f) {
        return "plot ({\\x}, {" + translate(FunctionEntity.modify(f.getFunction())) + "})";
    }

    private StringBuilder translate(ArrayList<String> tokenFunction) {
        StringBuilder result = new StringBuilder();
        Set<String> trig = Set.of("sin", "cos", "tan", "csc", "sec", "cot");
        Set<String> revTrig = Set.of("arcsin", "arccos", "arctan", "arccsc", "arcsec", "arccot");
        int i = 0;
        boolean previousWasValue = false;
        while (i < tokenFunction.size()) {
            boolean isSign = FunctionEntity.SIGN.contains(tokenFunction.get(i));
            if (!isSign && previousWasValue) {
                result.append("*");          // a value right after a value → multiply
            }
            previousWasValue = !isSign;
            if (FunctionEntity.SIGN.contains(tokenFunction.get(i))) {
                result.append(tokenFunction.get(i));
                i++;
            }
            else if (FunctionEntity.CONSTANT.contains(tokenFunction.get(i))) {
                if (tokenFunction.get(i).equals("x")) {
                    result.append("(\\x)");
                    i++;
                }
                else {
                    result.append(tokenFunction.get(i));
                    i++;
                }
            }
            else if (FunctionEntity.FUNCTIONS.contains(tokenFunction.get(i))) {
                //log function took three token: <log_>, <base number> and <bracket>
                if (tokenFunction.get(i).equals("log_")) {
                    result.append("(ln").append(translate(FunctionEntity.modify(tokenFunction.get(i + 2)))).
                            append("/ln(").append(tokenFunction.get(i + 1)).append("))");
                    i = i + 3;
                }
                else if (trig.contains(tokenFunction.get(i))) {
                    // TikZ has no csc, it calls it cosec
                    String name = tokenFunction.get(i).equals("csc") ? "cosec" : tokenFunction.get(i);
                    // TikZ trig reads its input in degrees; the user's x is radians, so deg() converts it
                    result.append(name).append("(deg").
                            append(translate(FunctionEntity.modify(tokenFunction.get(i + 1)))).append(")");
                    i = i + 2;
                }
                else if (revTrig.contains(tokenFunction.get(i))) {
                    String name = tokenFunction.get(i);
                    String inside = translate(FunctionEntity.modify(tokenFunction.get(i + 1))).toString();
                    // TikZ has no acsc/asec/acot, so use arccsc(u) = arcsin(1/u) and so on
                    if (name.equals("arccsc")) {
                        result.append("rad(asin(1/").append(inside).append("))");
                    }
                    else if (name.equals("arcsec")) {
                        result.append("rad(acos(1/").append(inside).append("))");
                    }
                    else if (name.equals("arccot")) {
                        result.append("rad(atan(1/").append(inside).append("))");
                    }
                    else {
                        // arcsin -> asin etc.; rad() turns TikZ's degree answer back into radians
                        String newFunction = name.substring(0, 1) + name.substring(3, 6);
                        result.append("rad(").append(newFunction).append(inside).append(")");
                    }
                    i = i + 2;
                }
                else {
                    result.append(tokenFunction.get(i))
                            .append(translate(FunctionEntity.modify(tokenFunction.get(i + 1))));
                    i = i + 2;
                }
            }
            else if (FunctionEntity.DIGIT.contains(String.valueOf(tokenFunction.get(i).charAt(0)))) {
                result.append(tokenFunction.get(i));
                i++;
            }
            // the recursion: when hit a bracket
            else {
                result.append("(");
                result.append(translate(FunctionEntity.modify(tokenFunction.get(i).
                        substring(1, tokenFunction.get(i).length() - 1))));
                result.append(")");
                i++;
            }
        }
        return result;
    }
}
