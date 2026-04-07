package com.placement.tracker.ui;

import com.placement.tracker.db.DatabaseHelper;
import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class RegistrationPanel extends JPanel implements Refreshable {
    private MainFrame mainFrame;
    private JTextField txtName, txtRollNo, txtBranch, txtYear, txtCgpa, txtEmail, txtPhone;
    private JPasswordField txtPassword;

    public RegistrationPanel(MainFrame mainFrame) {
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

        JButton btnRegister = new JButton("REGISTER");
        JButton btnBack = new JButton("BACK");
        Theme.styleButton(btnRegister);
        Theme.styleButton(btnBack);
        
        // Wrap buttons to keep strict sizes
        JPanel btnWrap = new JPanel(new GridLayout(1, 2, 15, 0));
        btnWrap.setOpaque(false);
        btnWrap.add(btnBack);
        btnWrap.add(btnRegister);
        
        formPanel.add(new JLabel("")); // empty cell
        formPanel.add(btnWrap);

        JLabel title = new JLabel("Student Registration");
        Theme.styleTitle(title);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(0, 0, 30, 0);
        card.add(title, gbc);

        gbc.gridy = 1;
        card.add(formPanel, gbc);
        
        add(card);

        btnBack.addActionListener(e -> mainFrame.navigateTo("LOGIN"));
        btnRegister.addActionListener(e -> registerStudent());
    }

    private void registerStudent() {
        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);
            
            // 1. Insert into users
            try (PreparedStatement uStmt = conn.prepareStatement("INSERT INTO users (username, password, role) VALUES (?, ?, 'STUDENT')", Statement.RETURN_GENERATED_KEYS)) {
                uStmt.setString(1, txtRollNo.getText().trim());
                uStmt.setString(2, new String(txtPassword.getPassword()));
                uStmt.executeUpdate();

                ResultSet rs = uStmt.getGeneratedKeys();
                if (rs.next()) {
                    int userId = rs.getInt(1);

                    // 2. Insert into students
                    try (PreparedStatement sStmt = conn.prepareStatement("INSERT INTO students (user_id, name, roll_number, branch, batch_year, cgpa, email, phone, placed) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'NO')")) {
                        sStmt.setInt(1, userId);
                        sStmt.setString(2, txtName.getText().trim());
                        sStmt.setString(3, txtRollNo.getText().trim());
                        sStmt.setString(4, txtBranch.getText().trim());
                        sStmt.setString(5, txtYear.getText().trim());
                        sStmt.setDouble(6, Double.parseDouble(txtCgpa.getText().trim()));
                        sStmt.setString(7, txtEmail.getText().trim());
                        sStmt.setString(8, txtPhone.getText().trim());
                        
                        sStmt.executeUpdate();
                    }
                }
                conn.commit();
                JOptionPane.showMessageDialog(this, "Registration Successful!");
                mainFrame.navigateTo("LOGIN");
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error during registration: " + ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        txtName.setText("");
        txtRollNo.setText("");
        txtBranch.setText("");
        txtYear.setText("");
        txtCgpa.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        txtPassword.setText("");
    }
}
