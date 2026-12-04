package data_access;

import use_case.export_project.ExportProjectDataAccessInterface;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ExportProjectDataAccessObject implements ExportProjectDataAccessInterface {

    @Override
    public void savePng(BufferedImage image, File destination) throws IOException {
        if (!ImageIO.write(image, "png", destination)) {
            throw new IOException("No PNG writer available.");
        }
    }
}