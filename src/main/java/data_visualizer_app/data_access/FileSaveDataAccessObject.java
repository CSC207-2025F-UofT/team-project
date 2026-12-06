package data_visualizer_app.data_access;
import data_visualizer_app.entity.DataTable;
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
    public void saveCsv(List<String> columnNames, List<List<Double>> rows, String filePath) {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
            writer.write(String.join(",", columnNames));
            writer.newLine();
            for (List<Double> row : rows) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < row.size(); i++) {
                    sb.append(row.get(i));
                    if (i < row.size() - 1) sb.append(",");
                }
                writer.write(sb.toString());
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
    public void savePdf(List<String> columnNames, List<List<Double>> rows, BufferedImage chartImage, String filePath) {
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();

            // 1. write the data
            if (columnNames != null) {
                document.add(new Paragraph(String.join(" | ", columnNames)));
                for (List<Double> row : rows) {
                    StringBuilder sb = new StringBuilder();
                    for (Double val : row) sb.append(val).append(" | ");
                    document.add(new Paragraph(sb.toString()));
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