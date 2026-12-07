package view;

import entity.CommunityPost;
import interface_adapter.ViewManagerModel;
import interface_adapter.browse_community.BrowseCommunityController;
import interface_adapter.browse_community.CommunityState;
import interface_adapter.browse_community.CommunityViewModel;
import interface_adapter.browse_community.CommunityViewModelListener;
import interface_adapter.home.HomeViewModel;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.List;

public class CommunityView extends JPanel implements ActionListener, CommunityViewModelListener {

    private final CommunityViewModel communityViewModel;
    private BrowseCommunityController browseCommunityController = null;
    private ViewManagerModel viewManagerModel = null;
    private CommunityPostDialogView activeDialog = null;

    // Main panels
    private final JPanel topPanel = new JPanel();
    private final JPanel gridPanel = new JPanel();
    private final JPanel centerWrapperPanel = new JPanel();

    // Top bar
    private final JButton homeButton = new JButton("Home");
    private final JLabel titleLabel = new JLabel("Community Collages", SwingConstants.CENTER);
    private final JButton logoutButton = new JButton("Log Out");

    private Runnable logoutAction = () -> {};

    public CommunityView(CommunityViewModel communityViewModel) {
        this.communityViewModel = communityViewModel;
        communityViewModel.addListener(this);

        setLayout(new BorderLayout());

        createTopPanel();
        createCenterPanel();

        add(topPanel, BorderLayout.NORTH);
        JScrollPane gridScrollPane = new JScrollPane(centerWrapperPanel);
        gridScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(gridScrollPane, BorderLayout.CENTER);

        initializeActionListeners();
    }

    private void createTopPanel() {
        topPanel.setLayout(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.add(homeButton);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.add(logoutButton);

        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 24f));

        topPanel.add(leftPanel, BorderLayout.WEST);
        topPanel.add(titleLabel, BorderLayout.CENTER);
        topPanel.add(rightPanel, BorderLayout.EAST);
    }

    private void createCenterPanel() {
        gridPanel.setLayout(new GridLayout(0, 4, 15, 15));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        centerWrapperPanel.setLayout(new BorderLayout());
        centerWrapperPanel.add(gridPanel, BorderLayout.NORTH);
    }

    private void initializeActionListeners() {
        homeButton.addActionListener(this);
        logoutButton.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == homeButton) {
            navigateTo(HomeViewModel.VIEW_NAME);
        } else if (source == logoutButton) {
            logoutAction.run(); //temp
        }
    }

    private void navigateTo(String viewName) {
        if (viewManagerModel != null) {
            viewManagerModel.setState(viewName);
            viewManagerModel.notifyViewChanged();
        }
    }

    public void setBrowseCommunityController(BrowseCommunityController browseCommunityController) {
        this.browseCommunityController = browseCommunityController;
    }

    public void setViewManagerModel(ViewManagerModel viewManagerModel) {
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void stateChanged() {
        CommunityState communityState = communityViewModel.getState();
        updateGridPanel(communityState);
        if (activeDialog != null) {
            activeDialog.updateView(communityState);
        }
    }

    private void updateGridPanel(CommunityState communityState) {
        gridPanel.removeAll();
        List<CommunityPost> posts = communityState.getPosts();
        if (posts != null) {
            for (CommunityPost post : posts) {
                gridPanel.add(createPostCard(post));
            }
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private JPanel createPostCard(CommunityPost post) {
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        cardPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        ImageIcon thumbnail = loadScaledThumbnail(post.getProjectFilePath());
        JLabel imagePlaceholder = (thumbnail != null)
                ? new JLabel(thumbnail)
                : new JLabel("Image", SwingConstants.CENTER);
        imagePlaceholder.setPreferredSize(new Dimension(160, 120));
        imagePlaceholder.setMaximumSize(new Dimension(160, 120));
        imagePlaceholder.setOpaque(true);
        imagePlaceholder.setBackground(Color.LIGHT_GRAY);
        imagePlaceholder.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        imagePlaceholder.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel postTitleLabel = new JLabel(post.getTitle());
        postTitleLabel.setFont(postTitleLabel.getFont().deriveFont(Font.BOLD, 14f));
        postTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel authorLabel = new JLabel(post.getAuthorDisplayName());
        authorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        cardPanel.add(imagePlaceholder);
        cardPanel.add(Box.createVerticalStrut(6));
        cardPanel.add(postTitleLabel);
        cardPanel.add(authorLabel);

        cardPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openPostPopup(post);
            }
        });

        return cardPanel;
    }

    private void openPostPopup(CommunityPost post) {
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        activeDialog = new CommunityPostDialogView(
                parentWindow,
                post,
                communityViewModel,
                browseCommunityController
        );
        activeDialog.setVisible(true);

        // Refresh posts from CSV after the modal dialog closes
        activeDialog = null;
        if (browseCommunityController != null) {
            browseCommunityController.loadCommunity();
        }
    }

    private ImageIcon loadScaledThumbnail(String imagePath) {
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
            java.awt.Image scaled = img.getScaledInstance(160, 120, java.awt.Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (IOException e) {
            return null;
        }
    }

    public void setLogoutAction(Runnable action) {
        this.logoutAction = action;
    }
}