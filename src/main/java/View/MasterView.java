package View;

import interface_adapter.MasterViewListener;
import interface_adapter.MasterViewManager;

import javax.swing.*;
import java.awt.*;

public class MasterView implements MasterViewListener {
    private final CardLayout cardLayout;
    private final JPanel views;
    private final MasterViewManager masterViewManager;

    public MasterView(JPanel views, CardLayout cardLayout, MasterViewManager masterViewManager) {
        this.views = views;
        this.cardLayout = cardLayout;
        this.masterViewManager = masterViewManager;
        this.masterViewManager.addListener(this);
    }


    @Override
    public void viewChanged() {
        cardLayout.show(views, masterViewManager.getCurrentViewName());
    }
}
