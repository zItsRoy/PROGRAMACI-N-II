package com.banco.front.view;

import com.banco.front.controller.BancoController;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private LoginPanel loginPanel;
    private DashboardPanel dashboardPanel;
    private BancoController controller;

    public MainFrame() {
        this.controller = new BancoController(this);
        initializeUI();
    }

    private void initializeUI() {
        setTitle("App Bancaria");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        loginPanel = new LoginPanel(controller);
        dashboardPanel = new DashboardPanel(controller);

        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(dashboardPanel, "DASHBOARD");

        add(mainPanel);
        showLogin();
    }

    public void showLogin() {
        cardLayout.show(mainPanel, "LOGIN");
    }

    public void showDashboard() {
        dashboardPanel.setWelcomeMessage(controller.getCurrentUsername());
        cardLayout.show(mainPanel, "DASHBOARD");
    }
}