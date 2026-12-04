package data_visualizer_app.data_access;

import data_visualizer_app.use_case.export.SaveDataAccessInterface;


// import for pdf
import com.lowagie.text.Document;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class FileSaveDataAccessObject implements SaveDataAccessInterface {

    @Override
    public void saveCsv(List<List<String>> data, String filePath) {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
            for (List<String> row : data) {
                writer.write(String.join(",", row));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Error saving CSV", e);
        }
    }

    @Override
    public void saveJpg(BufferedImage chartImage, String filePath) {
        try {
            BufferedImage rgbImage = new BufferedImage(chartImage.getWidth(), chartImage.getHeight(), BufferedImage.TYPE_INT_RGB);
            rgbImage.createGraphics().drawImage(chartImage, 0, 0, java.awt.Color.WHITE, null);
            ImageIO.write(rgbImage, "jpg", new File(filePath));
        } catch (IOException e) {
            throw new RuntimeException("Error saving JPG", e);
        }
    }

    @Override
    public void savePdf(List<List<String>> data, BufferedImage chartImage, String filePath) {
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();

            // 1. write the data
            if (data != null) {
                for (List<String> row : data) {
                    document.add(new Paragraph(String.join(" | ", row)));
                }
                document.add(new Paragraph("\n"));
            }

            // 2. chart
            if (chartImage != null) {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(chartImage, "png", baos);
                Image pdfImg = Image.getInstance(baos.toByteArray());
                pdfImg.scaleToFit(500, 400); //limit the chart to fit
                document.add(pdfImg);
            }

            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Error saving PDF", e);
        }
    }
}