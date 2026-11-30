package view;

import entity.CommunityPost;
import entity.User;
import interface_adapter.ViewManagerModel;
import interface_adapter.browse_community.BrowseCommunityController;
import interface_adapter.browse_community.CommunityState;
import interface_adapter.browse_community.CommunityViewModel;
import interface_adapter.browse_community.CommunityViewModelListener;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class CommunityView extends JPanel implements ActionListener, CommunityViewModelListener {

    private final CommunityViewModel communityViewModel;
    private BrowseCommunityController browseCommunityController = null;
    private ViewManagerModel viewManagerModel = null;

    // Main panels
    private final JPanel topPanel = new JPanel();
    private final JPanel gridPanel = new JPanel();
    private final JPanel centerWrapperPanel = new JPanel();

    // Top bar
    private final JButton homeButton = new JButton("Home");
    private final JLabel titleLabel = new JLabel("Community Collages", SwingConstants.CENTER);
    private final JButton logoutButton = new JButton("Log Out");

    // Active popup components
    private JDialog activePopup = null;
    private CommunityPost selectedPost = null;
    private JButton popupBackButton = null;
    private JButton popupDescriptionButton = null;
    private JButton popupLikeButton = null;
    private JPanel popupCommentsPanel = null;
    private JTextField popupCommentField = null;
    private JButton popupSubmitButton = null;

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
            navigateTo("home");
        } else if (source == logoutButton) {
            navigateTo("login");
        } else if (source == popupBackButton) {
            closePopup();
        } else if (source == popupDescriptionButton) {
            handleDescriptionAction();
        } else if (source == popupLikeButton) {
            handleLikeAction();
        } else if (source == popupSubmitButton) {
            handleCommentAction();
        }
    }

    private void handleLikeAction() {
        if (selectedPost == null || browseCommunityController == null) {
            return;
        }
        final CommunityState currentState = communityViewModel.getState();
        User currentUser = currentState.getUser();
        if (currentUser == null) {
            JOptionPane.showMessageDialog(activePopup, "Not logged in!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        browseCommunityController.execute(currentUser, selectedPost.getProjectId());
    }

    private void handleCommentAction() {
        if (selectedPost == null || browseCommunityController == null || popupCommentField == null) {
            return;
        }
        String commentText = popupCommentField.getText().trim();
        if (commentText.isEmpty()) {
            return;
        }
        final CommunityState currentState = communityViewModel.getState();
        User currentUser = currentState.getUser();
        if (currentUser == null) {
            JOptionPane.showMessageDialog(activePopup, "Not logged in!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        browseCommunityController.execute(currentUser, selectedPost.getProjectId(), commentText);
        popupCommentField.setText("");
    }

    private void navigateTo(String viewName) {
        if (viewManagerModel != null) {
            viewManagerModel.setState(viewName);
            viewManagerModel.notifyViewChanged();
        }
    }

    private void closePopup() {
        if (activePopup != null) {
            activePopup.dispose();
            activePopup = null;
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
        updatePopup(communityState);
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

        JLabel imagePlaceholder = new JLabel("Image", SwingConstants.CENTER);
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
        this.selectedPost = post;

        final CommunityState currentState = communityViewModel.getState();
        currentState.setLikes(post.getLikes());
        currentState.setComments(post.getComments());

        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        activePopup = new JDialog(parentWindow, post.getTitle(), Dialog.ModalityType.APPLICATION_MODAL);
        activePopup.setSize(700, 450);
        activePopup.setLocationRelativeTo(this);
        activePopup.setLayout(new BorderLayout(10, 10));

        // Popup top bar
        JPanel popupTopPanel = new JPanel(new BorderLayout());
        popupTopPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JPanel leftNavPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        popupBackButton = new JButton("Back");
        popupBackButton.addActionListener(this);
        leftNavPanel.add(popupBackButton);

        popupTopPanel.add(leftNavPanel, BorderLayout.WEST);
        activePopup.add(popupTopPanel, BorderLayout.NORTH);

        // Popup center (Left: Image + Info + Like | Right: Comments)
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));

        JPanel leftPanel = new JPanel(new BorderLayout(0, 10));
        JLabel imageBox = new JLabel("Image", SwingConstants.CENTER);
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

        popupDescriptionButton = new JButton("Description");
        popupDescriptionButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        popupDescriptionButton.addActionListener(this);

        textPanel.add(postTitle);
        textPanel.add(postAuthor);
        textPanel.add(Box.createVerticalStrut(6));
        textPanel.add(popupDescriptionButton);

        // BorderLayout.EAST stretches the button vertically to match textPanel's height
        popupLikeButton = new JButton();
        popupLikeButton.setFont(popupLikeButton.getFont().deriveFont(Font.BOLD, 18f));
        popupLikeButton.setPreferredSize(new Dimension(90, 0));
        popupLikeButton.addActionListener(this);

        infoPanel.add(textPanel, BorderLayout.WEST);
        infoPanel.add(popupLikeButton, BorderLayout.EAST);

        leftPanel.add(imageBox, BorderLayout.CENTER);
        leftPanel.add(infoPanel, BorderLayout.SOUTH);

        // Right side (Comments)
        JPanel rightPanel = new JPanel(new BorderLayout(0, 8));
        JLabel commentsLabel = new JLabel("Comments");
        commentsLabel.setFont(commentsLabel.getFont().deriveFont(Font.BOLD, 16f));

        popupCommentsPanel = new JPanel();
        popupCommentsPanel.setLayout(new BoxLayout(popupCommentsPanel, BoxLayout.Y_AXIS));
        JScrollPane commentsScrollPane = new JScrollPane(popupCommentsPanel);

        JPanel addCommentPanel = new JPanel(new BorderLayout(5, 0));
        popupCommentField = new JTextField();
        popupSubmitButton = new JButton("↑");
        popupSubmitButton.addActionListener(this);
        addCommentPanel.add(popupCommentField, BorderLayout.CENTER);
        addCommentPanel.add(popupSubmitButton, BorderLayout.EAST);

        rightPanel.add(commentsLabel, BorderLayout.NORTH);
        rightPanel.add(commentsScrollPane, BorderLayout.CENTER);
        rightPanel.add(addCommentPanel, BorderLayout.SOUTH);

        contentPanel.add(leftPanel);
        contentPanel.add(rightPanel);
        activePopup.add(contentPanel, BorderLayout.CENTER);

        updatePopup(currentState);
        activePopup.setVisible(true);
    }

    private void handleDescriptionAction() {
        if (selectedPost == null) {
            return;
        }
        String description = selectedPost.getDescription();
        if (description == null || description.isBlank()) {
            description = "";
        }
        JOptionPane.showMessageDialog(
                activePopup,
                description,
                "Description",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void updatePopup(CommunityState communityState) {
        if (activePopup == null || selectedPost == null) {
            return;
        }

        if (popupLikeButton != null) {
            List<String> likes = communityState.getLikes();
            int count = (likes != null) ? likes.size() : 0;
            User currentUser = communityState.getUser();
            boolean isLiked = currentUser != null && likes != null && likes.contains(currentUser.getUserId());
            popupLikeButton.setText((isLiked ? "♥ " : "♡ ") + count);
        }

        if (popupCommentsPanel != null) {
            popupCommentsPanel.removeAll();
            List<String> comments = communityState.getComments();
            if (comments != null) {
                for (String comment : comments) {
                    JLabel commentLabel = new JLabel("<html><body style='width: 220px'>" + comment + "</body></html>");
                    commentLabel.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
                    popupCommentsPanel.add(commentLabel);
                    popupCommentsPanel.add(new JSeparator());
                }
            }
            popupCommentsPanel.revalidate();
            popupCommentsPanel.repaint();
        }
    }
}