package com.placement.tracker.ui;

import com.placement.tracker.Session;
import com.placement.tracker.db.DatabaseHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class StudentDashboardPanel extends JPanel implements Refreshable {
    private JTable availTable, appliedTable;
    private DefaultTableModel availModel, appliedModel;

    public StudentDashboardPanel(MainFrame mainFrame) {
        setLayout(new BorderLayout(15, 15));
        setBackground(Theme.SECONDARY_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top Header
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel title = new JLabel("Student Dashboard");
        Theme.styleTitle(title);
        topBar.add(title, BorderLayout.WEST);

        JPanel topBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topBtns.setOpaque(false);
        JButton btnUpdateProfile = new JButton("Update Profile");
        JButton btnLogout = new JButton("Logout");
        Theme.styleButton(btnUpdateProfile);
        Theme.styleButton(btnLogout);
        
        btnUpdateProfile.addActionListener(e -> mainFrame.navigateTo("UPDATE_PROFILE"));
        btnLogout.addActionListener(e -> {
            Session.logout();
            mainFrame.navigateTo("LOGIN");
        });
        
        topBtns.add(btnUpdateProfile);
        topBtns.add(btnLogout);
        topBar.add(topBtns, BorderLayout.EAST);

        // Available Jobs
        availModel = new DefaultTableModel(new String[]{"Job ID", "Company", "Role", "Salary", "Location", "Min CGPA", "Branches", "Process", "Date", "Mode", "Desc"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        availTable = new JTable(availModel);
        Theme.styleTable(availTable);
        JScrollPane availScroll = new JScrollPane(availTable);
        availScroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel upperCard = new JPanel(new BorderLayout());
        Theme.styleCard(upperCard);
        
        JPanel upperHeader = new JPanel(new BorderLayout());
        upperHeader.setOpaque(false);
        JLabel lblAvail = new JLabel("Available Jobs");
        lblAvail.setFont(Theme.FONT_HEADER);
        lblAvail.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JButton btnApply = new JButton("Apply to Selected Job");
        Theme.styleButton(btnApply);
        JPanel applyBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        applyBtnPanel.setOpaque(false);
        applyBtnPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        applyBtnPanel.add(btnApply);
        
        upperHeader.add(lblAvail, BorderLayout.WEST);
        upperHeader.add(applyBtnPanel, BorderLayout.EAST);
        
        upperCard.add(upperHeader, BorderLayout.NORTH);
        upperCard.add(availScroll, BorderLayout.CENTER);

        // Applied Jobs
        appliedModel = new DefaultTableModel(new String[]{"App ID", "Company Name", "Role", "Location", "Branch", "Interview Date", "Status", "Placed"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { 
                // Allow editing status and placed for demonstration per User's "save and edit" request
                return column == 6 || column == 7; 
            }
        };
        appliedTable = new JTable(appliedModel);
        Theme.styleTable(appliedTable);
        JScrollPane appliedScroll = new JScrollPane(appliedTable);
        appliedScroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel lowerCard = new JPanel(new BorderLayout());
        Theme.styleCard(lowerCard);
        
        JPanel lowerHeader = new JPanel(new BorderLayout());
        lowerHeader.setOpaque(false);
        JLabel lblApplied = new JLabel("Applied Jobs");
        lblApplied.setFont(Theme.FONT_HEADER);
        lblApplied.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        // Add Buttons for Edit and Save on the Student Dashboard!
        JButton btnWithdraw = new JButton("Withdraw");
        JButton btnSave = new JButton("Save Edit");
        Theme.styleButton(btnWithdraw);
        Theme.styleButton(btnSave);
        
        btnWithdraw.setBackground(new Color(239, 68, 68)); // Red color
        
        JPanel lowerBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        lowerBtnPanel.setOpaque(false);
        lowerBtnPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        lowerBtnPanel.add(btnWithdraw);
        lowerBtnPanel.add(btnSave);

        lowerHeader.add(lblApplied, BorderLayout.WEST);
        lowerHeader.add(lowerBtnPanel, BorderLayout.EAST);

        lowerCard.add(lowerHeader, BorderLayout.NORTH);
        lowerCard.add(appliedScroll, BorderLayout.CENTER);

        // Center Container
        JPanel centerContainer = new JPanel(new GridLayout(2, 1, 0, 15));
        centerContainer.setOpaque(false);
        centerContainer.add(upperCard);
        centerContainer.add(lowerCard);

        add(topBar, BorderLayout.NORTH);
        add(centerContainer, BorderLayout.CENTER);

        // Apply actions
        btnApply.addActionListener(e -> handleApply());
        btnWithdraw.addActionListener(e -> handleWithdraw());
        btnSave.addActionListener(e -> handleSaveEdits());
    }

    private void handleApply() {
        int row = availTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a job to apply.");
            return;
        }
        int jobId = (int) availModel.getValueAt(row, 0);

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement("SELECT * FROM applications WHERE student_id = ? AND job_id = ?")) {
             
             // Check if already applied
             checkStmt.setInt(1, Session.getCurrentUserId());
             checkStmt.setInt(2, jobId);
             if (checkStmt.executeQuery().next()) {
                 JOptionPane.showMessageDialog(this, "You have already applied for this job.");
                 return;
             }

             // Insert application
             try (PreparedStatement insertStmt = conn.prepareStatement("INSERT INTO applications (student_id, job_id, status) VALUES (?, ?, 'Applied')")) {
                 insertStmt.setInt(1, Session.getCurrentUserId());
                 insertStmt.setInt(2, jobId);
                 insertStmt.executeUpdate();
                 JOptionPane.showMessageDialog(this, "Successfully Applied!");
                 refresh();
             }
             
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error applying: " + ex.getMessage());
        }
    }

    private void handleWithdraw() {
        int row = appliedTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a job application to withdraw.");
            return;
        }
        int appId = (int) appliedModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to withdraw this application?", "Confirm Withdraw", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM applications WHERE id = ?")) {
                stmt.setInt(1, appId);
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Application Withdrawn.");
                refresh();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error withdrawing: " + ex.getMessage());
            }
        }
    }

    private void handleSaveEdits() {
        if (appliedTable.isEditing()) {
            appliedTable.getCellEditor().stopCellEditing();
        }

        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);
            
            // 1. Update application statuses
            try (PreparedStatement stmt = conn.prepareStatement("UPDATE applications SET status = ? WHERE id = ?")) {
                for (int i = 0; i < appliedModel.getRowCount(); i++) {
                    stmt.setString(1, String.valueOf(appliedModel.getValueAt(i, 6))); // Status
                    stmt.setInt(2, (int) appliedModel.getValueAt(i, 0)); // App ID
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }
            
            // 2. Update student placed status (takes the first row's value if it exists, since they should all be consistent for one student)
            if (appliedModel.getRowCount() > 0) {
                try (PreparedStatement stmt = conn.prepareStatement("UPDATE students SET placed = ? WHERE user_id = ?")) {
                    stmt.setString(1, String.valueOf(appliedModel.getValueAt(0, 7))); // Placed
                    stmt.setInt(2, Session.getCurrentUserId());
                    stmt.executeUpdate();
                }
            }
            
            conn.commit();
            JOptionPane.showMessageDialog(this, "Changes saved successfully.");
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving: " + ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        if (Session.getCurrentUserId() == null) return;
        
        availModel.setRowCount(0);
        appliedModel.setRowCount(0);

        try (Connection conn = DatabaseHelper.getConnection(); Statement stmt = conn.createStatement()) {
            
            ResultSet rsJobs = stmt.executeQuery("SELECT * FROM jobs");
            while (rsJobs.next()) {
                availModel.addRow(new Object[]{
                    rsJobs.getInt("id"),
                    rsJobs.getString("company_name"),
                    rsJobs.getString("job_role"),
                    rsJobs.getString("salary"),
                    rsJobs.getString("location"),
                    rsJobs.getDouble("min_cgpa"),
                    rsJobs.getString("branches"),
                    rsJobs.getString("interview_process"),
                    rsJobs.getString("interview_date"),
                    rsJobs.getString("mode"),
                    rsJobs.getString("description")
                });
            }

            try (PreparedStatement pst = conn.prepareStatement(
                    "SELECT a.id, j.company_name, j.job_role, j.location, s.branch, j.interview_date, a.status, s.placed " +
                    "FROM applications a " +
                    "JOIN jobs j ON a.job_id = j.id " +
                    "JOIN students s ON a.student_id = s.user_id " +
                    "WHERE a.student_id = ?")) {
                
                pst.setInt(1, Session.getCurrentUserId());
                ResultSet rsApps = pst.executeQuery();
                while (rsApps.next()) {
                    appliedModel.addRow(new Object[]{
                        rsApps.getInt("id"),
                        rsApps.getString("company_name"),
                        rsApps.getString("job_role"),
                        rsApps.getString("location"),
                        rsApps.getString("branch"),
                        rsApps.getString("interview_date"),
                        rsApps.getString("status"),
                        rsApps.getString("placed")
                    });
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
