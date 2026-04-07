package com.placement.tracker.ui;

import com.placement.tracker.Session;
import com.placement.tracker.db.DatabaseHelper;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginPanel extends JPanel implements Refreshable {
    private MainFrame mainFrame;
    private boolean isAdminMode = true;

    private JButton btnAdmin;
    private JButton btnStudent;
    private JTextField txtId;
    private JPasswordField txtPassword;
    private JButton btnRegister;
    private JButton btnLogin;

    public LoginPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new GridBagLayout());
        setBackground(Theme.SECONDARY_COLOR);

        JPanel card = new JPanel(new GridBagLayout());
        Theme.styleCard(card);

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL; // Make everything stretch evenly

        btnAdmin = new JButton("Admin");
        btnStudent = new JButton("Student");
        Theme.styleButton(btnAdmin);
        Theme.styleButton(btnStudent);
        
        btnAdmin.addActionListener(e -> setMode(true));
        btnStudent.addActionListener(e -> setMode(false));

        JPanel togglePanel = new JPanel(new GridLayout(1, 2, 20, 0));
        togglePanel.setOpaque(false);
        togglePanel.add(btnAdmin);
        togglePanel.add(btnStudent);
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        contentPanel.add(togglePanel, gbc);

        JLabel lblId = new JLabel("ID");
        Theme.styleLabel(lblId);
        txtId = new JTextField(15);
        Theme.styleTextField(txtId);

        JPanel idPanel = new JPanel(new BorderLayout(10, 0));
        idPanel.setOpaque(false);
        lblId.setPreferredSize(new Dimension(100, 30));
        idPanel.add(lblId, BorderLayout.WEST);
        idPanel.add(txtId, BorderLayout.CENTER);

        gbc.gridy = 1;
        contentPanel.add(idPanel, gbc);

        JLabel lblPass = new JLabel("Password");
        Theme.styleLabel(lblPass);
        txtPassword = new JPasswordField(15);
        Theme.styleTextField(txtPassword);

        JPanel passPanel = new JPanel(new BorderLayout(10, 0));
        passPanel.setOpaque(false);
        lblPass.setPreferredSize(new Dimension(100, 30));
        passPanel.add(lblPass, BorderLayout.WEST);
        passPanel.add(txtPassword, BorderLayout.CENTER);

        gbc.gridy = 2;
        contentPanel.add(passPanel, gbc);

        btnRegister = new JButton("Register");
        btnLogin = new JButton("Login");
        Theme.styleButton(btnRegister);
        Theme.styleButton(btnLogin);
        
        // Use a wrapper panel to prevent layout jumping
        JPanel btnWrapper = new JPanel();
        btnWrapper.setLayout(new BoxLayout(btnWrapper, BoxLayout.Y_AXIS));
        btnWrapper.setOpaque(false);
        btnWrapper.add(btnRegister);
        btnWrapper.add(Box.createVerticalStrut(10));
        btnWrapper.add(btnLogin);

        // Limit width by setting maximum size or align center
        btnRegister.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);

        gbc.gridy = 3; gbc.insets = new Insets(20, 10, 10, 10);
        contentPanel.add(btnWrapper, gbc);

        card.add(contentPanel);
        add(card);

        // Events
        btnRegister.addActionListener(e -> mainFrame.navigateTo("REGISTRATION"));
        btnLogin.addActionListener(e -> handleLogin());
        
        setMode(true); // Initialize
    }

    private void setMode(boolean admin) {
        isAdminMode = admin;
        
        // Show selection visually by changing text
        btnAdmin.setText(admin ? "➤ Admin" : "Admin");
        btnStudent.setText(admin ? "Student" : "➤ Student");
        
        // Only show Register button for student mode, but keep layout stable
        btnRegister.setVisible(!admin);
        
        revalidate();
        repaint();
    }

    private void handleLogin() {
        String idStr = txtId.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (idStr.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter ID and Password.");
            return;
        }

        String role = isAdminMode ? "ADMIN" : "STUDENT";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE username = ? AND password = ? AND role = ?")) {
            stmt.setString(1, idStr);
            stmt.setString(2, pass);
            stmt.setString(3, role);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Session.login(rs.getInt("id"), rs.getString("username"), rs.getString("role"));
                txtId.setText("");
                txtPassword.setText("");
                if (isAdminMode) {
                    mainFrame.navigateTo("ADMIN_DASHBOARD");
                } else {
                    mainFrame.navigateTo("STUDENT_DASHBOARD");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials or role mismatch.");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        txtId.setText("");
        txtPassword.setText("");
    }
}
