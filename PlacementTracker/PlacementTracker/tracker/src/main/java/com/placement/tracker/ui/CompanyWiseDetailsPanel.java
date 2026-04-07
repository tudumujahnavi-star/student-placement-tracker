package com.placement.tracker.ui;

import com.placement.tracker.db.DatabaseHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class CompanyWiseDetailsPanel extends JPanel implements Refreshable {
    private JComboBox<String> cbJobs;
    private Map<String, Integer> jobMap;

    private JLabel lblCompanyName;
    private JLabel lblJobRole;
    private JLabel lblInterviewDate;
    private JLabel lblLocation;

    private JTable applicationsTable;
    private DefaultTableModel applicationsModel;

    public CompanyWiseDetailsPanel(MainFrame mainFrame) {
        setLayout(new BorderLayout(15, 15));
        setBackground(Theme.SECONDARY_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel title = new JLabel("Company Wise Student Details");
        Theme.styleTitle(title);
        topBar.add(title, BorderLayout.WEST);

        JButton btnBack = new JButton("Back");
        Theme.styleButton(btnBack);
        btnBack.addActionListener(e -> mainFrame.navigateTo("ADMIN_DASHBOARD"));
        topBar.add(btnBack, BorderLayout.EAST);

        // Job Selection & Details Panel
        JPanel detailsPanel = new JPanel(new BorderLayout(10, 10));
        Theme.styleCard(detailsPanel);

        // Job Selector
        JPanel selectorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        selectorPanel.setOpaque(false);
        selectorPanel.add(new JLabel("Select Job/Company: "));
        cbJobs = new JComboBox<>();
        jobMap = new HashMap<>();
        selectorPanel.add(cbJobs);
        detailsPanel.add(selectorPanel, BorderLayout.NORTH);

        // Details Grid
        JPanel gridPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        gridPanel.setOpaque(false);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        lblCompanyName = new JLabel("Company Name: ");
        lblJobRole = new JLabel("Role: ");
        lblInterviewDate = new JLabel("Interview Date: ");
        lblLocation = new JLabel("Location: ");
        
        gridPanel.add(lblCompanyName);
        gridPanel.add(lblJobRole);
        gridPanel.add(lblInterviewDate);
        gridPanel.add(lblLocation);

        detailsPanel.add(gridPanel, BorderLayout.CENTER);
        
        // Applications Table
        JPanel tableContainer = new JPanel(new BorderLayout());
        Theme.styleCard(tableContainer);
        JLabel lblStudents = new JLabel("Student Applications");
        lblStudents.setFont(Theme.FONT_HEADER);
        lblStudents.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        tableContainer.add(lblStudents, BorderLayout.NORTH);

        applicationsModel = new DefaultTableModel(new String[]{"App ID", "Student Name", "Roll Number", "Branch", "CGPA", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Only Status is editable
                return column == 5;
            }
        };
        applicationsTable = new JTable(applicationsModel);
        Theme.styleTable(applicationsTable);
        
        // Status ComboBox for Table Editor
        JComboBox<String> cbStatus = new JComboBox<>(new String[]{"Applied", "Shortlisted", "Rejected", "Placed"});
        applicationsTable.getColumnModel().getColumn(5).setCellEditor(new DefaultCellEditor(cbStatus));

        JScrollPane scrollPane = new JScrollPane(applicationsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        tableContainer.add(scrollPane, BorderLayout.CENTER);

        JPanel botBtnsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botBtnsPanel.setOpaque(false);
        JButton btnSave = new JButton("Save Status Changes");
        Theme.styleButton(btnSave);
        btnSave.addActionListener(e -> saveApplicationStatuses());
        botBtnsPanel.add(btnSave);
        tableContainer.add(botBtnsPanel, BorderLayout.SOUTH);

        JPanel bodyPanel = new JPanel(new BorderLayout(15, 15));
        bodyPanel.setOpaque(false);
        bodyPanel.add(detailsPanel, BorderLayout.NORTH);
        bodyPanel.add(tableContainer, BorderLayout.CENTER);
        
        add(topBar, BorderLayout.NORTH);
        add(bodyPanel, BorderLayout.CENTER);
        
        // We will manually register the listener later to avoid issues during init
    }

    private void loadJobs() {
        // Remove all action listeners momentarily
        for(java.awt.event.ActionListener al : cbJobs.getActionListeners()) {
            cbJobs.removeActionListener(al);
        }
        
        cbJobs.removeAllItems();
        jobMap.clear();

        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, company_name, job_role FROM jobs")) {
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("company_name") + " - " + rs.getString("job_role");
                cbJobs.addItem(name);
                jobMap.put(name, id);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        cbJobs.addActionListener(e -> loadJobDetailsAndApplications());
        
        if (cbJobs.getItemCount() > 0) {
            cbJobs.setSelectedIndex(0);
            loadJobDetailsAndApplications();
        } else {
            clearDetails();
        }
    }

    private void clearDetails() {
        lblCompanyName.setText("Company Name: ");
        lblJobRole.setText("Role: ");
        lblInterviewDate.setText("Interview Date: ");
        lblLocation.setText("Location: ");
        applicationsModel.setRowCount(0);
    }

    private void loadJobDetailsAndApplications() {
        String selected = (String) cbJobs.getSelectedItem();
        if (selected == null || !jobMap.containsKey(selected)) {
            clearDetails();
            return;
        }

        int jobId = jobMap.get(selected);

        applicationsModel.setRowCount(0);

        try (Connection conn = DatabaseHelper.getConnection()) {
            // Load Job details
            try (PreparedStatement stmt = conn.prepareStatement("SELECT * FROM jobs WHERE id = ?")) {
                stmt.setInt(1, jobId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    lblCompanyName.setText("Company Name: " + rs.getString("company_name"));
                    lblJobRole.setText("Role: " + rs.getString("job_role"));
                    lblInterviewDate.setText("Interview Date: " + rs.getString("interview_date"));
                    lblLocation.setText("Location: " + rs.getString("location"));
                }
            }

            // Load applications
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT a.id, s.name, s.roll_number, s.branch, s.cgpa, a.status " +
                    "FROM applications a " +
                    "JOIN students s ON a.student_id = s.user_id " +
                    "WHERE a.job_id = ?")) {
                stmt.setInt(1, jobId);
                ResultSet rsApps = stmt.executeQuery();
                while (rsApps.next()) {
                    applicationsModel.addRow(new Object[]{
                            rsApps.getInt("id"),
                            rsApps.getString("name"),
                            rsApps.getString("roll_number"),
                            rsApps.getString("branch"),
                            rsApps.getDouble("cgpa"),
                            rsApps.getString("status")
                    });
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void saveApplicationStatuses() {
        if (applicationsTable.isEditing()) {
            applicationsTable.getCellEditor().stopCellEditing();
        }

        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);
            
            try (PreparedStatement stmt = conn.prepareStatement("UPDATE applications SET status = ? WHERE id = ?")) {
                for (int i = 0; i < applicationsModel.getRowCount(); i++) {
                    stmt.setString(1, String.valueOf(applicationsModel.getValueAt(i, 5))); // Status
                    stmt.setInt(2, (int) applicationsModel.getValueAt(i, 0)); // App ID
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }
            conn.commit();
            JOptionPane.showMessageDialog(this, "Application statuses saved successfully.");
            loadJobDetailsAndApplications(); // Refresh table
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving statuses: " + ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        loadJobs();
    }
}
