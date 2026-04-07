package com.placement.tracker.ui;

import com.placement.tracker.Session;
import com.placement.tracker.db.DatabaseHelper;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UpdateProfilePanel extends JPanel implements Refreshable {
    private MainFrame mainFrame;
    private JTextField txtName, txtRollNo, txtBranch, txtYear, txtCgpa, txtEmail, txtPhone;
    private JPasswordField txtPassword;

    public UpdateProfilePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new GridBagLayout());
        setBackground(Theme.SECONDARY_COLOR);

        JPanel card = new JPanel(new GridBagLayout());
        Theme.styleCard(card);

        JPanel formPanel = new JPanel(new GridLayout(9, 2, 10, 15));
        formPanel.setOpaque(false);

        formPanel.add(new JLabel("Name:"));
        txtName = new JTextField();
        Theme.styleTextField(txtName);
        formPanel.add(txtName);

        formPanel.add(new JLabel("Roll Number:"));
        txtRollNo = new JTextField();
        Theme.styleTextField(txtRollNo);
        txtRollNo.setEditable(false); // ID should usually not change
        formPanel.add(txtRollNo);

        formPanel.add(new JLabel("Branch:"));
        txtBranch = new JTextField();
        Theme.styleTextField(txtBranch);
        formPanel.add(txtBranch);

        formPanel.add(new JLabel("Year:"));
        txtYear = new JTextField();
        Theme.styleTextField(txtYear);
        formPanel.add(txtYear);

        formPanel.add(new JLabel("CGPA:"));
        txtCgpa = new JTextField();
        Theme.styleTextField(txtCgpa);
        formPanel.add(txtCgpa);

        formPanel.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        Theme.styleTextField(txtEmail);
        formPanel.add(txtEmail);

        formPanel.add(new JLabel("Phone:"));
        txtPhone = new JTextField();
        Theme.styleTextField(txtPhone);
        formPanel.add(txtPhone);

        formPanel.add(new JLabel("Password:"));
        txtPassword = new JPasswordField();
        Theme.styleTextField(txtPassword);
        formPanel.add(txtPassword);

        JButton btnUpdate = new JButton("UPDATE");
        JButton btnBack = new JButton("BACK");
        Theme.styleButton(btnUpdate);
        Theme.styleButton(btnBack);

        JPanel btnWrap = new JPanel(new GridLayout(1, 2, 15, 0));
        btnWrap.setOpaque(false);
        btnWrap.add(btnBack);
        btnWrap.add(btnUpdate);

        formPanel.add(new JLabel("")); 
        formPanel.add(btnWrap);

        JLabel title = new JLabel("Update Profile");
        Theme.styleTitle(title);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(0, 0, 30, 0);
        card.add(title, gbc);

        gbc.gridy = 1;
        card.add(formPanel, gbc);
        
        add(card);

        btnBack.addActionListener(e -> mainFrame.navigateTo("STUDENT_DASHBOARD"));
        btnUpdate.addActionListener(e -> updateStudent());
    }

    private void updateStudent() {
        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);
            
            double cgpa = 0.0;
            try {
                if (!txtCgpa.getText().trim().isEmpty()) {
                    cgpa = Double.parseDouble(txtCgpa.getText().trim());
                }
            } catch (NumberFormatException ignored) {}

            // 1. Update students table
            try (PreparedStatement sStmt = conn.prepareStatement(
                    "UPDATE students SET name=?, branch=?, batch_year=?, cgpa=?, email=?, phone=? WHERE user_id=?")) {
                sStmt.setString(1, txtName.getText().trim());
                sStmt.setString(2, txtBranch.getText().trim());
                sStmt.setString(3, txtYear.getText().trim());
                sStmt.setDouble(4, cgpa);
                sStmt.setString(5, txtEmail.getText().trim());
                sStmt.setString(6, txtPhone.getText().trim());
                sStmt.setInt(7, Session.getCurrentUserId());
                sStmt.executeUpdate();
            }

            // 2. Update users table password if changed
            String newPassword = new String(txtPassword.getPassword());
            if (!newPassword.isEmpty()) {
                try (PreparedStatement uStmt = conn.prepareStatement("UPDATE users SET password=? WHERE id=?")) {
                    uStmt.setString(1, newPassword);
                    uStmt.setInt(2, Session.getCurrentUserId());
                    uStmt.executeUpdate();
                }
            }

            conn.commit();
            JOptionPane.showMessageDialog(this, "Profile Updated!");
            mainFrame.navigateTo("STUDENT_DASHBOARD");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        if (Session.getCurrentUserId() == null) return;
        
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                 "SELECT u.password, s.name, s.roll_number, s.branch, s.batch_year, s.cgpa, s.email, s.phone " +
                 "FROM users u JOIN students s ON u.id = s.user_id WHERE u.id = ?")) {
            
            pst.setInt(1, Session.getCurrentUserId());
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                txtName.setText(rs.getString("name"));
                txtRollNo.setText(rs.getString("roll_number"));
                txtBranch.setText(rs.getString("branch"));
                txtYear.setText(rs.getString("batch_year"));
                txtCgpa.setText(String.valueOf(rs.getDouble("cgpa")));
                txtEmail.setText(rs.getString("email"));
                txtPhone.setText(rs.getString("phone"));
                txtPassword.setText(rs.getString("password"));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
