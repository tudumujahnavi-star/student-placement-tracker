package com.placement.tracker.ui;

import com.placement.tracker.Session;
import com.placement.tracker.db.DatabaseHelper;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class AdminDashboardPanel extends JPanel implements Refreshable {
    private MainFrame mainFrame;
    private JTable studentsTable, jobsTable;
    private DefaultTableModel studentsModel, jobsModel;
    private JPanel chartsPanel;

    public AdminDashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(15, 15)); // Add spacing
        setBackground(Theme.SECONDARY_COLOR); // Use secondary color to contrast with cards
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top Header
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel title = new JLabel("Admin Dashboard");
        Theme.styleTitle(title);
        topBar.add(title, BorderLayout.WEST);
        
        // Top/Center: Students Table
        studentsModel = new DefaultTableModel(new String[]{"Name", "Roll No", "Year", "Branch", "Phone", "CGPA", "Email", "Placed"}, 0);
        studentsTable = new JTable(studentsModel);
        Theme.styleTable(studentsTable);
        JScrollPane studentScroll = new JScrollPane(studentsTable);
        studentScroll.setBorder(BorderFactory.createEmptyBorder()); // Remove old border
        
        JPanel studentPanel = new JPanel(new BorderLayout());
        Theme.styleCard(studentPanel);
        JLabel stdLbl = new JLabel("Registered Students");
        stdLbl.setFont(Theme.FONT_HEADER);
        stdLbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        studentPanel.add(stdLbl, BorderLayout.NORTH);
        studentPanel.add(studentScroll, BorderLayout.CENTER);

        // Right Panel: Charts and Job Posting button
        chartsPanel = new JPanel(new GridLayout(2, 1, 0, 15)); // Add spacing between charts
        chartsPanel.setPreferredSize(new Dimension(350, 0));
        chartsPanel.setOpaque(false);

        JPanel rightPanel = new JPanel(new BorderLayout(0, 15)); // Spacing
        rightPanel.setOpaque(false);
        rightPanel.add(chartsPanel, BorderLayout.CENTER);

        JButton btnJobPosting = new JButton("Job Posting");
        Theme.styleButton(btnJobPosting);
        btnJobPosting.addActionListener(e -> mainFrame.navigateTo("JOB_POST"));
        
        JButton btnCompanyWise = new JButton("Company Wise Details");
        Theme.styleButton(btnCompanyWise);
        btnCompanyWise.addActionListener(e -> mainFrame.navigateTo("COMPANY_WISE_DETAILS"));
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(btnCompanyWise);
        btnPanel.add(btnJobPosting);
        
        topBar.add(btnPanel, BorderLayout.EAST); // Put this button in the top bar!

        // Bottom: Jobs table
        jobsModel = new DefaultTableModel(new String[]{"ID", "Company", "Role", "Interview date", "Location"}, 0);
        jobsTable = new JTable(jobsModel);
        Theme.styleTable(jobsTable);
        JScrollPane jobsScroll = new JScrollPane(jobsTable);
        jobsScroll.setBorder(BorderFactory.createEmptyBorder()); // Remove default scroll border
        jobsScroll.setPreferredSize(new Dimension(0, 200));

        JPanel jobsPanel = new JPanel(new BorderLayout());
        Theme.styleCard(jobsPanel);
        JLabel jobsLbl = new JLabel("Jobs & Drives");
        jobsLbl.setFont(Theme.FONT_HEADER);
        jobsLbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        jobsPanel.add(jobsLbl, BorderLayout.NORTH);
        jobsPanel.add(jobsScroll, BorderLayout.CENTER);
        
        JPanel botBtnsPanel = new JPanel();
        botBtnsPanel.setOpaque(false);
        JButton btnSave = new JButton("Save Changes");
        JButton btnExit = new JButton("Logout");
        Theme.styleButton(btnSave);
        Theme.styleButton(btnExit);

        btnExit.addActionListener(e -> {
            Session.logout();
            mainFrame.navigateTo("LOGIN");
        });
        
        btnSave.addActionListener(e -> {
            if (studentsTable.isEditing()) studentsTable.getCellEditor().stopCellEditing();
            if (jobsTable.isEditing()) jobsTable.getCellEditor().stopCellEditing();
            saveData();
        });

        botBtnsPanel.add(btnSave);
        botBtnsPanel.add(btnExit);

        jobsPanel.add(botBtnsPanel, BorderLayout.SOUTH);

        add(topBar, BorderLayout.NORTH);
        add(studentPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
        add(jobsPanel, BorderLayout.SOUTH);
    }

    private void loadCharts() {
        chartsPanel.removeAll();
        try (Connection conn = DatabaseHelper.getConnection(); Statement stmt = conn.createStatement()) {
            
            // Placed vs Not Placed
            DefaultPieDataset<String> placedDs = new DefaultPieDataset<>();
            ResultSet rsPlaced = stmt.executeQuery("SELECT placed, COUNT(*) as c FROM students GROUP BY placed");
            while (rsPlaced.next()) {
                String status = rsPlaced.getString("placed");
                status = (status == null || status.trim().isEmpty()) ? "PENDING/NO" : status.toUpperCase();
                placedDs.setValue(status + " (" + rsPlaced.getInt("c") + ")", rsPlaced.getInt("c"));
            }
            JFreeChart placedChart = ChartFactory.createPieChart("Placement Status", placedDs, false, true, false);
            Theme.styleChart(placedChart);
            chartsPanel.add(new ChartPanel(placedChart));

            // Branches
            DefaultPieDataset<String> branchDs = new DefaultPieDataset<>();
            ResultSet rsBranch = stmt.executeQuery("SELECT branch, COUNT(*) as c FROM students GROUP BY branch");
            while (rsBranch.next()) {
                String branch = rsBranch.getString("branch");
                branch = (branch == null || branch.trim().isEmpty()) ? "UNASSIGNED" : branch.toUpperCase();
                branchDs.setValue(branch + " (" + rsBranch.getInt("c") + ")", rsBranch.getInt("c"));
            }
            JFreeChart branchChart = ChartFactory.createPieChart("Branches", branchDs, false, true, false);
            Theme.styleChart(branchChart);
            chartsPanel.add(new ChartPanel(branchChart));

        } catch (Exception e) {
            e.printStackTrace();
        }
        chartsPanel.revalidate();
        chartsPanel.repaint();
    }

    private void loadData() {
        studentsModel.setRowCount(0);
        jobsModel.setRowCount(0);

        try (Connection conn = DatabaseHelper.getConnection(); Statement stmt = conn.createStatement()) {
            ResultSet rsStudents = stmt.executeQuery("SELECT * FROM students");
            while (rsStudents.next()) {
                studentsModel.addRow(new Object[]{
                        rsStudents.getString("name"),
                        rsStudents.getString("roll_number"),
                        rsStudents.getString("batch_year"),
                        rsStudents.getString("branch"),
                        rsStudents.getString("phone"),
                        rsStudents.getDouble("cgpa"),
                        rsStudents.getString("email"),
                        rsStudents.getString("placed")
                });
            }

            ResultSet rsJobs = stmt.executeQuery("SELECT * FROM jobs");
            while (rsJobs.next()) {
                jobsModel.addRow(new Object[]{
                        rsJobs.getInt("id"),
                        rsJobs.getString("company_name"),
                        rsJobs.getString("job_role"),
                        rsJobs.getString("interview_date"),
                        rsJobs.getString("location")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveData() {
        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(
                    "UPDATE students SET name=?, batch_year=?, branch=?, phone=?, cgpa=?, email=?, placed=? WHERE roll_number=?")) {
                for (int i = 0; i < studentsModel.getRowCount(); i++) {
                    stmt.setString(1, String.valueOf(studentsModel.getValueAt(i, 0))); // name
                    stmt.setString(2, String.valueOf(studentsModel.getValueAt(i, 2))); // year
                    stmt.setString(3, String.valueOf(studentsModel.getValueAt(i, 3))); // branch
                    stmt.setString(4, String.valueOf(studentsModel.getValueAt(i, 4))); // phone
                    
                    try {
                        stmt.setDouble(5, Double.parseDouble(String.valueOf(studentsModel.getValueAt(i, 5)))); // cgpa
                    } catch (NumberFormatException ignored) {
                        stmt.setDouble(5, 0.0);
                    }
                    
                    stmt.setString(6, String.valueOf(studentsModel.getValueAt(i, 6))); // email
                    stmt.setString(7, String.valueOf(studentsModel.getValueAt(i, 7))); // placed
                    stmt.setString(8, String.valueOf(studentsModel.getValueAt(i, 1))); // roll number
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }

            try (PreparedStatement stmt = conn.prepareStatement(
                    "UPDATE jobs SET company_name=?, job_role=?, interview_date=?, location=? WHERE id=?")) {
                for (int i = 0; i < jobsModel.getRowCount(); i++) {
                    stmt.setString(1, String.valueOf(jobsModel.getValueAt(i, 1))); // company
                    stmt.setString(2, String.valueOf(jobsModel.getValueAt(i, 2))); // role
                    stmt.setString(3, String.valueOf(jobsModel.getValueAt(i, 3))); // date
                    stmt.setString(4, String.valueOf(jobsModel.getValueAt(i, 4))); // location
                    stmt.setInt(5, Integer.parseInt(String.valueOf(jobsModel.getValueAt(i, 0)))); // id
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }

            conn.commit();
            JOptionPane.showMessageDialog(this, "All changes saved successfully.");
            refresh();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving data: " + ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        loadData();
        loadCharts();
    }
}
