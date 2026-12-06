package data_access;
import entity.Canvas;
import entity.ColourPalette;
import entity.Drawing;
import entity.Image;
import entity.Layer;
import entity.Project;
import entity.Stroke;
import entity.Shape;

import javax.imageio.ImageIO;
import java.awt.geom.Point2D;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class ProjectFileWriter {
    public Path write(Project project, Path directory) throws IOException{
        Files.createDirectories(directory);
        List<String> rows = new ArrayList<>();

        rows.add(row("PROJECT",
                project.getId(),
                project.getName(),
                project.getIsPublished()));

        Canvas canvas = project.getCanvas();
        rows.add(row("CANVAS", canvas.getWidth(),
                canvas.getHeight(),
                canvas.getBackgroundColor()));

        ColourPalette palette = project.getPalette();
        rows.add(row(
                "PALETTE",
                palette.getName(),
                palette.getBaseColour(),
                palette.getSchemeType(),
                String.join(";", palette.getColours())
        ));

        int imageNumber = 0;
        for (Layer layer : canvas.getLayers()) {
            if (layer instanceof Drawing) {
                Drawing drawing = (Drawing) layer;

                rows.add(layerRow("DRAWING", drawing));

                for (Stroke stroke : drawing.getStrokes()) {
                    rows.add(row(
                            "STROKE",
                            stroke.getColour(),
                            stroke.getWidth(),
                            encodePoints(stroke.getPoints())
                    ));
                }
            } else if (layer instanceof Image) {
                Image image = (Image) layer;

                Path imagePath = directory.resolve(
                        "image-" + imageNumber++ + ".png"
                ).toAbsolutePath();

                boolean written = ImageIO.write(
                        image.getEditedImage(),
                        "png",
                        imagePath.toFile()
                );

                if (!written) {
                    throw new IOException(
                            "No PNG writer is available."
                    );
                }

                rows.add(
                        layerRow("IMAGE", image)
                                + ","
                                + csvValue(imagePath.toString())
                );
            } else if (layer instanceof Shape) {
                Shape shape = (Shape) layer;
                rows.add(layerRow("SHAPE", shape) + "," + row(shape.getType(), shape.getColour(), shape.getWidth(), shape.getSize()));
            } else {
                throw new IOException(
                        "Unsupported layer type: "
                                + layer.getClass().getSimpleName()
                );
            }
        }

        Path projectPath =
                directory.resolve("project.csv").toAbsolutePath();

        Files.write(
                projectPath,
                rows,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE
        );

        return projectPath;
    }

    private String layerRow(String type, Layer layer)
            throws IOException {
        return row(
                type,
                layer.getLayerId(),
                layer.getName(),
                layer.isVisible(),
                layer.getX(),
                layer.getY(),
                layer.getTransparency()
        );
    }

    private String encodePoints(List<Point2D.Double> points) {
        List<String> encoded = new ArrayList<>();

        for (Point2D.Double point : points) {
            encoded.add(point.x + ":" + point.y);
        }

        return String.join(";", encoded);
    }

    private String row(Object... values) throws IOException {
        List<String> columns = new ArrayList<>();

        for (Object value : values) {
            columns.add(csvValue(value));
        }

        return String.join(",", columns);
    }

    private String csvValue(Object value) throws IOException {
        String text = value == null ? "" : value.toString();

        if (text.contains(",")
                || text.contains("\n")
                || text.contains("\r")) {
            throw new IOException(
                    "The current project format does not support "
                            + "commas or line breaks in text fields."
            );
        }

        return text;
    }
}
