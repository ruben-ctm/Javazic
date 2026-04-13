package com.musicapp.view.gui;

import com.musicapp.model.service.AudioPlayerService;
import com.musicapp.model.service.AuthService;
import com.musicapp.model.service.CatalogService;
import com.musicapp.model.service.PlaylistService;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;

    private LoginPanel loginPanel;
    private DashboardPanel dashboardPanel;
    private SplashPanel splashPanel;

    public MainFrame(AuthService authService, CatalogService catalogService, PlaylistService playlistService, AudioPlayerService audioService) {
        setTitle("Javazic");
        setSize(1000, 700);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setBackground(new Color(18, 18, 18));

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        loginPanel = new LoginPanel(this, authService);
        dashboardPanel = new DashboardPanel(this, authService, catalogService, playlistService, audioService);
        splashPanel = new SplashPanel(this::showLogin);

        mainPanel.add(splashPanel, "SPLASH");
        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(dashboardPanel, "DASHBOARD");

        add(mainPanel);

        // Start with splash
        cardLayout.show(mainPanel, "SPLASH");
        splashPanel.start();
    }

    public void showLogin() {
        dashboardPanel.clear();
        cardLayout.show(mainPanel, "LOGIN");
    }

    public void showDashboard() {
        dashboardPanel.refresh();
        cardLayout.show(mainPanel, "DASHBOARD");
    }
}
