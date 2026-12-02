package org.accessgraph.view;

import java.awt.Color;

/**
 * The colours the map is drawn in. The map is kept quiet on purpose: land, water and green space in soft
 * tones, roads a shade apart from the land, and only a little text, so the stations drawn on top are what
 * stands out. There is one set of colours for a light appearance and one for a dark appearance.
 */
final class MapStyle {
    static final MapStyle LIGHT = light();
    static final MapStyle DARK = dark();

    boolean dark;
    Color land;
    Color green;
    Color sand;
    Color water;
    Color commercial;
    Color industrial;
    Color hospital;
    Color education;
    Color building;
    Color buildingEdge;
    Color aeroway;
    /** Ordinary streets and their outline. */
    Color road;
    Color roadEdge;
    /** Main roads, which carry a slightly stronger outline than side streets. */
    Color mainRoadEdge;
    Color highway;
    Color highwayEdge;
    Color path;
    Color rail;
    /** Text for towns, for districts, for street names and for water. */
    Color placeText;
    Color districtText;
    Color streetText;
    Color waterText;
    /** Painted around text so that it stays readable over lines and areas. */
    Color halo;
    /** The small plates that carry a highway's number. */
    Color plate;
    Color plateEdge;
    Color plateText;
    /** The discs that mark landmarks, by what kind of place they are. */
    Color parkMark;
    Color healthMark;
    Color learningMark;
    Color sightMark;
    Color civicMark;
    Color travelMark;
    Color shopMark;
    /** The ring around a landmark's disc, and how far its name's colour is pulled toward plain text. */
    Color markRing;
    Color markInk;

    private MapStyle() { }

    private static MapStyle light() {
        MapStyle style = new MapStyle();
        style.land = new Color(0xF5F3EE);
        style.green = new Color(0xCFE6B8);
        style.sand = new Color(0xF3ECD6);
        style.water = new Color(0xAFD3F2);
        style.commercial = new Color(0xF8F0DE);
        style.industrial = new Color(0xEEECE6);
        style.hospital = new Color(0xF8E7E5);
        style.education = new Color(0xF1ECDF);
        style.building = new Color(0xEBE8E0);
        style.buildingEdge = new Color(0xE0DCD2);
        style.aeroway = new Color(0xE4E2DC);
        style.road = new Color(0xFFFFFF);
        style.roadEdge = new Color(0xE2DFD8);
        style.mainRoadEdge = new Color(0xD3D6DB);
        style.highway = new Color(0xF9E2AE);
        style.highwayEdge = new Color(0xE9C98A);
        style.path = new Color(0xE8E4DA);
        style.rail = new Color(0xCDCAC3);
        style.placeText = new Color(0x3F3E44);
        style.districtText = new Color(0x77757B);
        style.streetText = new Color(0x7D7A74);
        style.waterText = new Color(0x4F7FB0);
        style.halo = new Color(255, 255, 255, 225);
        style.plate = new Color(0xFFFFFF);
        style.plateEdge = new Color(0xB9BCC2);
        style.plateText = new Color(0x55585E);
        style.parkMark = new Color(0x3F9E55);
        style.healthMark = new Color(0xD9534F);
        style.learningMark = new Color(0x9A6B45);
        style.sightMark = new Color(0x8A63C9);
        style.civicMark = new Color(0x6B7C93);
        style.travelMark = new Color(0x3478C6);
        style.shopMark = new Color(0xDD8A1E);
        style.markRing = new Color(0xFFFFFF);
        style.markInk = new Color(0x1D1D1F);
        return style;
    }

    private static MapStyle dark() {
        MapStyle style = new MapStyle();
        style.dark = true;
        style.land = new Color(0x24272B);
        style.green = new Color(0x21402B);
        style.sand = new Color(0x39372B);
        style.water = new Color(0x15324F);
        style.commercial = new Color(0x2D2C29);
        style.industrial = new Color(0x282A2E);
        style.hospital = new Color(0x35292B);
        style.education = new Color(0x2E2D29);
        style.building = new Color(0x2C2F34);
        style.buildingEdge = new Color(0x353940);
        style.aeroway = new Color(0x30343A);
        style.road = new Color(0x3E4249);
        style.roadEdge = new Color(0x1F2226);
        style.mainRoadEdge = new Color(0x1B1E22);
        style.highway = new Color(0x7A6431);
        style.highwayEdge = new Color(0x4A3D1F);
        style.path = new Color(0x343840);
        style.rail = new Color(0x3A3E45);
        style.placeText = new Color(0xD9DBE0);
        style.districtText = new Color(0x9DA1A8);
        style.streetText = new Color(0x9498A0);
        style.waterText = new Color(0x74A8DB);
        style.halo = new Color(28, 30, 33, 225);
        style.plate = new Color(0x3A3E45);
        style.plateEdge = new Color(0x5A5F68);
        style.plateText = new Color(0xD0D3D8);
        style.parkMark = new Color(0x49B062);
        style.healthMark = new Color(0xE4635F);
        style.learningMark = new Color(0xB48358);
        style.sightMark = new Color(0x9D79DA);
        style.civicMark = new Color(0x8191A8);
        style.travelMark = new Color(0x4A90DE);
        style.shopMark = new Color(0xE79A32);
        style.markRing = new Color(0x1C1E21);
        style.markInk = new Color(0xFFFFFF);
        return style;
    }
}
