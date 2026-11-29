package view.homepage;

import interface_adapter.set_profile_picture.SetProfilePictureController;
import interface_adapter.set_profile_picture.SetProfilePictureState;
import interface_adapter.set_profile_picture.SetProfilePictureViewModel;
import interface_adapter.view_profile.ViewProfileState;
import interface_adapter.view_profile.ViewProfileViewModel;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Keeps the profile card at the top of Home in sync with View Profile and Set Profile Picture,
 * and makes the camera icon open a file chooser. HomePageView itself stays free of
 * view-model code: it only has showUserProfile(...), setAvatar(...) and setProfileActions(...).
 */
public final class ProfileCardBinder {
    private final HomePageView homePageView;
    private final ViewProfileViewModel viewProfileViewModel;
    private final SetProfilePictureViewModel setProfilePictureViewModel;
    private final SetProfilePictureController setProfilePictureController;

    public ProfileCardBinder(HomePageView homePageView,
                             ViewProfileViewModel viewProfileViewModel,
                             SetProfilePictureViewModel setProfilePictureViewModel,
                             SetProfilePictureController setProfilePictureController) {
        this.homePageView = homePageView;
        this.viewProfileViewModel = viewProfileViewModel;
        this.setProfilePictureViewModel = setProfilePictureViewModel;
        this.setProfilePictureController = setProfilePictureController;
        viewProfileViewModel.addPropertyChangeListener(event -> showProfile());
        setProfilePictureViewModel.addPropertyChangeListener(event -> showNewPicture());
        // The pencil does nothing because usernames can't be changed; the camera changes the picture.
        homePageView.setProfileActions(() -> { }, this::choosePicture);
    }

    private void choosePicture() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Images", "png", "jpg", "jpeg"));
        if (chooser.showOpenDialog(homePageView) == JFileChooser.APPROVE_OPTION) {
            setProfilePictureController.execute(chooser.getSelectedFile().getPath());
        }
    }

    /** View Profile finished: show the username, level, XP and picture. */
    private void showProfile() {
        ViewProfileState state = viewProfileViewModel.getState();
        if (state.getErrorMessage() != null) {
            JOptionPane.showMessageDialog(homePageView, state.getErrorMessage());
            return;
        }
        homePageView.showUserProfile(state.getUsername(), state.getLevel(),
                state.getExpIntoLevel(), state.getExpPerLevel());
        homePageView.setAvatar(loadPicture(state.getProfilePicturePath()));
    }

    /** Set Profile Picture finished: show the new picture, or the error. */
    private void showNewPicture() {
        SetProfilePictureState state = setProfilePictureViewModel.getState();
        if (state.getErrorMessage() != null) {
            JOptionPane.showMessageDialog(homePageView, state.getErrorMessage());
            return;
        }
        homePageView.setAvatar(loadPicture(state.getProfilePicturePath()));
    }

    /** Loads the picture, or returns null (the placeholder) if there is none or it can't be read. */
    private static Image loadPicture(String path) {
        if (path == null) {
            return null;
        }
        try {
            return ImageIO.read(new File(path));
        } catch (IOException e) {
            return null;
        }
    }
}