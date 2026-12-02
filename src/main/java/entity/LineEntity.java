package entity;

import java.util.ArrayList;

/*
A lineEntity is a curve line made of two <endPoints> and <midPoints>. Where two end points are the
two end of the line. Two mid points are responsible for the detailed shape/curvature of the line.
 */
public class LineEntity extends TargetEntity {
    private ArrayList<CoordinatePair> endPoints;
    private ArrayList<CoordinatePair> midPoints;


    public LineEntity(String name, String solid, String color,
                      ArrayList<CoordinatePair> endPoints, ArrayList<CoordinatePair> midPoints) {
        super(name, solid, color, null);
        if (endPoints.size() != 2 || midPoints.size() > 2) {
            throw new IllegalArgumentException("you have too much control points or don't have two endpoints.");
        }
        this.endPoints = endPoints;
        this.midPoints = midPoints;
    }

    public ArrayList<CoordinatePair> getEndPoints() {
        return endPoints;
    }

    public ArrayList<CoordinatePair> getMidPoints() {
        return midPoints;
    }
}
