package view;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

public class DishDetailsDialog extends JDialog {

    public DishDetailsDialog(Window owner, String dishName,
                             String country,
                             String imageUrl,
                             String dishInstruction) {
        super(owner);
        this.setTitle("Dish Details");
        this.setSize(620, 400);
        this.setLayout(null);
        this.setModal(false);

        JLabel nameLabel = new JLabel(dishName);
        nameLabel.setBounds(15, 15, 570, 45);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 15));

        JLabel countryLabel = new JLabel(country);
        countryLabel.setBounds(15, 40, 450, 45);

        if (imageUrl != null){
            JLabel imageLabel = new JLabel();
            try {
                BufferedImage image = ImageIO.read(new URL(imageUrl));
                if (image == null) {
                    throw new IOException("Unsupported image");
                }
                Image scaledImage = image.getScaledInstance(
                        270, 240, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaledImage));
            } catch (IOException e) {
                imageLabel.setText("Image unavailable");
            }
            imageLabel.setBounds(15, 90, 270,240);
            this.add(imageLabel);
        }

        JLabel instructionLabel = new JLabel("<html><body style='width: 215px;'>" + dishInstruction + "<html>");
        instructionLabel.setVerticalAlignment(SwingConstants.TOP);
        JScrollPane instructionScrollPane = new JScrollPane(instructionLabel);

        instructionScrollPane.setBounds(300, 90, 300, 250);
        JLabel instructionTitle = new JLabel("Instructions");
        instructionTitle.setFont(new Font("Arial", Font.BOLD, 14));
        instructionTitle.setVerticalAlignment(SwingConstants.TOP);
        instructionTitle.setBounds(300, 60, 100, 50);
        this.add(nameLabel);
        this.add(countryLabel);
        this.add(instructionTitle);
        this.add(instructionScrollPane);

        setLocationRelativeTo(owner);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }
}
