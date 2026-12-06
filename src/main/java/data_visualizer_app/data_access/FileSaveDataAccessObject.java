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

import java.awt.Graphics2D;
import java.awt.Font;
import java.awt.FontMetrics;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.Element;

public class FileSaveDataAccessObject implements SaveDataAccessInterface {

    @Override
    public void saveCsv(DataTable dataTable, String filePath) {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
            writer.write(String.join(",", dataTable.getColumnNames()));
            writer.newLine();
            for (List<Double> row : dataTable.getRows()) {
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
            Graphics2D g2d = rgbImage.createGraphics();
            g2d.drawImage(chartImage, 0, 0, java.awt.Color.WHITE, null);

            // 👇 新增：在图片上画水印
            g2d.setFont(new Font("Arial", Font.BOLD, 24));
            g2d.setColor(new java.awt.Color(150, 150, 150, 100)); // 半透明灰色
            String watermarkText = "Exported by DataViz";
            FontMetrics metrics = g2d.getFontMetrics(g2d.getFont());
            int x = rgbImage.getWidth() - metrics.stringWidth(watermarkText) - 20;
            int y = rgbImage.getHeight() - 20;
            g2d.drawString(watermarkText, x, y);

            // 👇 新增：释放画笔资源
            g2d.dispose();


            ImageIO.write(rgbImage, "jpg", new File(filePath));
        } catch (IOException e) {
            throw new RuntimeException("Error saving JPG", e);
        }
    }

    @Override
    public void savePdf(DataTable dataTable, BufferedImage chartImage, String filePath) {
        Document document = new Document();
        try {
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();

            // 1. write the data
            if (dataTable != null && dataTable.getColumnNames() != null) {
                document.add(new Paragraph(String.join(" | ", dataTable.getColumnNames())));
                for (List<Double> row : dataTable.getRows()) {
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

            PdfContentByte canvas = writer.getDirectContent(); // 放在底层，不遮挡文字
            canvas.saveState();
            BaseFont bf = BaseFont.createFont(BaseFont.HELVETICA_BOLD, BaseFont.WINANSI, BaseFont.EMBEDDED);
            canvas.setFontAndSize(bf, 60);
            canvas.setColorFill(new java.awt.Color(200, 200, 200, 80)); // 浅灰色透明

            canvas.beginText();
            canvas.showTextAligned(Element.ALIGN_CENTER, "DATAVIZ REPORT",
                    document.getPageSize().getWidth() / 2,
                    document.getPageSize().getHeight() / 2,
                    45); // 倾斜 45 度
            canvas.endText();
            canvas.restoreState();

            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Error saving PDF", e);
        }
    }
}