package view;

import entity.CommunityPost;
import entity.User;
import interface_adapter.browse_community.BrowseCommunityController;
import interface_adapter.browse_community.CommunityState;
import interface_adapter.browse_community.CommunityViewModel;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.List;

public class CommunityPostDialogView extends JDialog implements ActionListener {

    private final CommunityPost post;
    private final CommunityViewModel communityViewModel;
    private final BrowseCommunityController browseCommunityController;

    private final JButton backButton = new JButton("Back");
    private final JButton descriptionButton = new JButton("Description");
    private final JButton likeButton = new JButton();
    private final JPanel commentsPanel = new JPanel();
    private final JTextField commentField = new JTextField();
    private final JButton submitButton = new JButton("↑");

    public CommunityPostDialogView(Window owner,
                                   CommunityPost post,
                                   CommunityViewModel communityViewModel,
                                   BrowseCommunityController browseCommunityController) {
        super(owner, post.getTitle(), ModalityType.APPLICATION_MODAL);
        this.post = post;
        this.communityViewModel = communityViewModel;
        this.browseCommunityController = browseCommunityController;

        CommunityState currentState = communityViewModel.getState();
        currentState.setLikes(post.getLikes());
        currentState.setComments(post.getComments());

        setSize(700, 450);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        add(createTopPanel(), BorderLayout.NORTH);
        add(createContentPanel(), BorderLayout.CENTER);

        initializeActionListeners();
        updateView(currentState);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JPanel leftNavPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftNavPanel.add(backButton);

        topPanel.add(leftNavPanel, BorderLayout.WEST);
        return topPanel;
    }

    private JPanel createContentPanel() {
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));

        contentPanel.add(createLeftPanel());
        contentPanel.add(createRightPanel());
        return contentPanel;
    }

    private JPanel createLeftPanel() {
        JPanel leftPanel = new JPanel(new BorderLayout(0, 10));

        ImageIcon previewIcon = loadScaledThumbnail(post.getProjectFilePath(), 300, 260);
        JLabel imageBox = (previewIcon != null)
                ? new JLabel(previewIcon)
                : new JLabel("Image", SwingConstants.CENTER);
        imageBox.setOpaque(true);
        imageBox.setBackground(Color.LIGHT_GRAY);
        imageBox.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        JPanel infoPanel = new JPanel(new BorderLayout(10, 0));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel postTitle = new JLabel(post.getTitle());
        postTitle.setFont(postTitle.getFont().deriveFont(Font.BOLD, 16f));
        postTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel postAuthor = new JLabel(post.getAuthorDisplayName());
        postAuthor.setAlignmentX(Component.LEFT_ALIGNMENT);

        descriptionButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        textPanel.add(postTitle);
        textPanel.add(postAuthor);
        textPanel.add(Box.createVerticalStrut(6));
        textPanel.add(descriptionButton);

        likeButton.setFont(likeButton.getFont().deriveFont(Font.BOLD, 18f));
        likeButton.setPreferredSize(new Dimension(90, 0));

        infoPanel.add(textPanel, BorderLayout.WEST);
        infoPanel.add(likeButton, BorderLayout.EAST);

        leftPanel.add(imageBox, BorderLayout.CENTER);
        leftPanel.add(infoPanel, BorderLayout.SOUTH);
        return leftPanel;
    }

    private JPanel createRightPanel() {
        JPanel rightPanel = new JPanel(new BorderLayout(0, 8));

        JLabel commentsLabel = new JLabel("Comments");
        commentsLabel.setFont(commentsLabel.getFont().deriveFont(Font.BOLD, 16f));

        commentsPanel.setLayout(new BoxLayout(commentsPanel, BoxLayout.Y_AXIS));
        JScrollPane commentsScrollPane = new JScrollPane(commentsPanel);

        JPanel addCommentPanel = new JPanel(new BorderLayout(5, 0));
        addCommentPanel.add(commentField, BorderLayout.CENTER);
        addCommentPanel.add(submitButton, BorderLayout.EAST);

        rightPanel.add(commentsLabel, BorderLayout.NORTH);
        rightPanel.add(commentsScrollPane, BorderLayout.CENTER);
        rightPanel.add(addCommentPanel, BorderLayout.SOUTH);
        return rightPanel;
    }

    private void initializeActionListeners() {
        backButton.addActionListener(this);
        descriptionButton.addActionListener(this);
        likeButton.addActionListener(this);
        submitButton.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == backButton) {
            dispose();
        } else if (source == descriptionButton) {
            handleDescriptionAction();
        } else if (source == likeButton) {
            handleLikeAction();
        } else if (source == submitButton) {
            handleCommentAction();
        }
    }

    // pop up for description button
    private void handleDescriptionAction() {
        String description = post.getDescription();
        if (description == null || description.isBlank()) {
            description = "";
        }
        JOptionPane.showMessageDialog(
                this,
                description,
                "Description",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void handleLikeAction() {
        if (browseCommunityController == null) {
            return;
        }
        User currentUser = communityViewModel.getState().getUser();
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "Not logged in!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        browseCommunityController.execute(post.getProjectId());
    }

    private void handleCommentAction() {
        if (browseCommunityController == null) {
            return;
        }
        String commentText = commentField.getText().trim();
        if (commentText.isEmpty()) {
            return;
        }
        User currentUser = communityViewModel.getState().getUser();
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "Not logged in!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        browseCommunityController.execute(post.getProjectId(), commentText);
        commentField.setText("");
    }

    public void updateView(CommunityState communityState) {
        List<String> likes = communityState.getLikes();
        int count = (likes != null) ? likes.size() : 0;
        User currentUser = communityState.getUser();
        boolean isLiked = currentUser != null && likes != null && likes.contains(currentUser.getUserId());
        likeButton.setText((isLiked ? "♥ " : "♡ ") + count);

        commentsPanel.removeAll();
        List<String> comments = communityState.getComments();
        if (comments != null) {
            for (String comment : comments) {
                JLabel commentLabel = new JLabel("<html><body style='width: 220px'>" + comment + "</body></html>");
                commentLabel.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
                commentsPanel.add(commentLabel);
                commentsPanel.add(new JSeparator());
            }
        }
        commentsPanel.revalidate();
        commentsPanel.repaint();
    }

    private ImageIcon loadScaledThumbnail(String imagePath, int width, int height) {
        if (imagePath == null || imagePath.isBlank()) {
            return null;
        }
        try {
            BufferedImage img;
            if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
                img = ImageIO.read(new URL(imagePath));
            } else {
                File file = new File(imagePath);
                if (!file.exists()) {
                    return null;
                }
                img = ImageIO.read(file);
            }
            if (img == null) {
                return null;
            }
            java.awt.Image scaled = img.getScaledInstance(width, height, java.awt.Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (IOException e) {
            return null;
        }
    }
}