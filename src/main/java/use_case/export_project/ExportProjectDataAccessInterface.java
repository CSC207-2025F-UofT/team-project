package use_case.export_project;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public interface ExportProjectDataAccessInterface {
    void savePng(BufferedImage image, File destination) throws IOException;
}