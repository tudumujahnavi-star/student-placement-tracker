package com.placement.tracker.ui;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;

    public MainFrame() {
        setTitle("Placement Tracking System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Add panels
        mainPanel.add(new LoginPanel(this), "LOGIN");
        mainPanel.add(new RegistrationPanel(this), "REGISTRATION");
        mainPanel.add(new AdminDashboardPanel(this), "ADMIN_DASHBOARD");
        mainPanel.add(new JobPostingPanel(this), "JOB_POST");
        mainPanel.add(new StudentDashboardPanel(this), "STUDENT_DASHBOARD");
        mainPanel.add(new UpdateProfilePanel(this), "UPDATE_PROFILE");
        mainPanel.add(new CompanyWiseDetailsPanel(this), "COMPANY_WISE_DETAILS");

        add(mainPanel);
        cardLayout.show(mainPanel, "LOGIN");
    }

    public void navigateTo(String panelName) {
        cardLayout.show(mainPanel, panelName);
        
        // Refresh panel content when navigating if possible
        java.awt.Component[] components = mainPanel.getComponents();
        for (java.awt.Component comp : components) {
            if (comp.isVisible() && comp instanceof Refreshable) {
                ((Refreshable) comp).refresh();
            }
        }
    }
}
