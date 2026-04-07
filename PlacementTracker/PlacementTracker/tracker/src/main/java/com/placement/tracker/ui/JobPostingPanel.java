package com.placement.tracker.ui;

import com.placement.tracker.db.DatabaseHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class JobPostingPanel extends JPanel implements Refreshable {
    private MainFrame mainFrame;
    private JTextField txtCompany, txtRole, txtSalary, txtLocation, txtCgpa, txtBranches, txtDate, txtMode;
    private JTextArea txtProcess, txtDesc;
    private JTable jobsTable;
    private DefaultTableModel jobsModel;
    
    public JobPostingPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(Theme.SECONDARY_COLOR);

        // Left Panel: Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Theme.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Post Job Drive");
        Theme.styleTitle(title);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.insets = new Insets(10, 10, 20, 10);
        formPanel.add(title, gbc);

        gbc.gridwidth = 1; gbc.insets = new Insets(5, 5, 5, 5);

        String[] labels = {"Company Name:", "Job Role:", "Salary:", "Location:", "Minimum CGPA:", "Branches:", "Interview Process:", "Interview Date:", "Mode:", "Description:"};
        JComponent[] fields = new JComponent[10];

        txtCompany = new JTextField(15); fields[0] = txtCompany;
        txtRole = new JTextField(15); fields[1] = txtRole;
        txtSalary = new JTextField(15); fields[2] = txtSalary;
        txtLocation = new JTextField(15); fields[3] = txtLocation;
        txtCgpa = new JTextField(15); fields[4] = txtCgpa;
        txtBranches = new JTextField(15); fields[5] = txtBranches;
        
        txtProcess = new JTextArea(3, 15);
        txtProcess.setLineWrap(true);
        fields[6] = new JScrollPane(txtProcess);
        
        txtDate = new JTextField(15); fields[7] = txtDate;
        txtMode = new JTextField(15); fields[8] = txtMode;
        
        txtDesc = new JTextArea(3, 15);
        txtDesc.setLineWrap(true);
        fields[9] = new JScrollPane(txtDesc);

        for (int i = 0; i < labels.length; i++) {
            gbc.gridy = i + 1;
            gbc.gridx = 0;
            formPanel.add(new JLabel(labels[i]), gbc);
            
            gbc.gridx = 1;
            formPanel.add(fields[i], gbc);
        }

        JPanel btnPanel = new JPanel();
        btnPanel.setOpaque(false);
        JButton btnPost = new JButton("Post Drive");
        JButton btnBack = new JButton("Back");
        Theme.styleButton(btnPost);
        Theme.styleButton(btnBack);
        btnPanel.add(btnPost);
        btnPanel.add(btnBack);

        gbc.gridy = labels.length + 1;
        gbc.gridx = 0; gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);

        JPanel outerFormPanel = new JPanel(new BorderLayout());
        outerFormPanel.setBackground(Theme.WHITE);
        outerFormPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        outerFormPanel.add(formPanel, BorderLayout.NORTH);
        
        JScrollPane formScroll = new JScrollPane(outerFormPanel);
        formScroll.setBorder(null);

        // Right Panel: Table
        jobsModel = new DefaultTableModel(new String[]{"ID", "Company", "Role", "Salary", "Location", "CGPA", "Branches", "Process", "Date", "Mode", "Desc"}, 0);
        jobsTable = new JTable(jobsModel);
        Theme.styleTable(jobsTable);
        JScrollPane tableScroll = new JScrollPane(jobsTable);
        
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(tableScroll, BorderLayout.CENTER);

        JPanel tableBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnEdit = new JButton("Edit");
        JButton btnDelete = new JButton("Delete");
        Theme.styleButton(btnEdit);
        Theme.styleButton(btnDelete);
        tableBtns.add(btnEdit);
        tableBtns.add(btnDelete);
        rightPanel.add(tableBtns, BorderLayout.SOUTH);

        add(formScroll, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        // Events
        btnBack.addActionListener(e -> mainFrame.navigateTo("ADMIN_DASHBOARD"));
        btnPost.addActionListener(e -> postJob());
        btnDelete.addActionListener(e -> deleteJob());
    }

    private void postJob() {
        try {
            double cgpa = 0.0;
            if (!txtCgpa.getText().trim().isEmpty()) {
                cgpa = Double.parseDouble(txtCgpa.getText().trim());
            }

            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("INSERT INTO jobs (company_name, job_role, salary, location, min_cgpa, branches, interview_process, interview_date, mode, description) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                
                stmt.setString(1, txtCompany.getText().trim());
                stmt.setString(2, txtRole.getText().trim());
                stmt.setString(3, txtSalary.getText().trim());
                stmt.setString(4, txtLocation.getText().trim());
                stmt.setDouble(5, cgpa);
                stmt.setString(6, txtBranches.getText().trim());
                stmt.setString(7, txtProcess.getText().trim());
                stmt.setString(8, txtDate.getText().trim());
                stmt.setString(9, txtMode.getText().trim());
                stmt.setString(10, txtDesc.getText().trim());
                
                stmt.executeUpdate();
                refresh();
                JOptionPane.showMessageDialog(this, "Job posted successfully.");

                // Clear fields
                txtCompany.setText(""); txtRole.setText(""); txtSalary.setText("");
                txtLocation.setText(""); txtCgpa.setText(""); txtBranches.setText("");
                txtProcess.setText(""); txtDate.setText(""); txtMode.setText(""); txtDesc.setText("");
            }
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Minimum CGPA must be a valid number.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteJob() {
        int row = jobsTable.getSelectedRow();
        if (row < 0) return;
        int id = Integer.parseInt(jobsModel.getValueAt(row, 0).toString());
        
        try (Connection conn = DatabaseHelper.getConnection(); PreparedStatement stmt = conn.prepareStatement("DELETE FROM jobs WHERE id = ?")) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
            refresh();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public void refresh() {
        jobsModel.setRowCount(0);
        try (Connection conn = DatabaseHelper.getConnection(); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT * FROM jobs");
            while (rs.next()) {
                jobsModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("company_name"),
                    rs.getString("job_role"),
                    rs.getString("salary"),
                    rs.getString("location"),
                    rs.getDouble("min_cgpa"),
                    rs.getString("branches"),
                    rs.getString("interview_process"),
                    rs.getString("interview_date"),
                    rs.getString("mode"),
                    rs.getString("description")
                });
            }
        } catch (Exception e) {}
    }
}
