package com.campuscomplaint.ui;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import com.campuscomplaint.model.*;
import com.campuscomplaint.service.ComplaintService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class ManagerDashboard extends JPanel {
    private MainFrame parent;
    private String managerId;
    private JTable complaintTable;
    private DefaultTableModel tableModel;
    private JTextArea reportArea;
    
    public ManagerDashboard(MainFrame parent, String managerId, String name) {
        this.parent = parent;
        this.managerId = managerId;
        setLayout(new BorderLayout());
        setBackground(ColorScheme.BACKGROUND);
        
        TopStripPanel topStrip = new TopStripPanel("Manager Dashboard - " + name);
        add(topStrip, BorderLayout.NORTH);
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, createButtonPanel(), createTablePanel());
        splitPane.setDividerLocation(200);
        add(splitPane, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton logoutBtn = new JButton("Logout");
        ColorScheme.styleButton(logoutBtn);
        logoutBtn.addActionListener(e -> logout());
        
        JButton statsBtn = new JButton("Show Statistics");
        ColorScheme.styleButton(statsBtn);
        statsBtn.addActionListener(e -> showStatistics());
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(statsBtn);
        btnPanel.add(logoutBtn);
        bottomPanel.add(btnPanel, BorderLayout.EAST);
        
        add(bottomPanel, BorderLayout.SOUTH);
        
        loadComplaints();
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));
        panel.setBackground(ColorScheme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JButton refreshBtn = new JButton("Refresh");
        JButton reportBtn = new JButton("Resolver Report");
        JButton addResolverBtn = new JButton("Add Resolver");
        
        ColorScheme.styleButton(refreshBtn);
        ColorScheme.styleButton(reportBtn);
        ColorScheme.styleButton(addResolverBtn);
        
        refreshBtn.addActionListener(e -> loadComplaints());
        reportBtn.addActionListener(e -> showResolverReport());
        addResolverBtn.addActionListener(e -> showAddResolverDialog());
        
        panel.add(refreshBtn);
        panel.add(reportBtn);
        panel.add(addResolverBtn);
        
        return panel;
    }
    
  private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel("Complaints Record");
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(ColorScheme.PRIMARY_DARK);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        String[] columns = {"ID", "User", "Category", "Title", "Status", "Deadline", "Resolver", "Feedback"};
        tableModel = new DefaultTableModel(columns, 0);
        complaintTable = new JTable(tableModel);
        complaintTable.getTableHeader().setBackground(ColorScheme.PRIMARY_BLUE);
        complaintTable.getTableHeader().setForeground(Color.BLACK);
        
        JScrollPane scrollPane = new JScrollPane(complaintTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void loadComplaints() {
        tableModel.setRowCount(0);
        List<Complaint> complaints = ComplaintService.getAllComplaints();
        for (Complaint c : complaints) {
            String status = c.getStatusPercent() + "%";
            if (c.getStatusPercent() == 100) status = "Resolved";
            String feedback = c.getFeedback() == -1 ? "Pending" : c.getFeedback() + "%";
            String deadline = formatDeadline(c.getDeadline());
            tableModel.addRow(new Object[]{
                c.getComplaintId(), c.getUserId(), c.getCategory().getCategoryType(),
                c.getTitle(), status, deadline, c.getResolverId(), feedback
            });
        }
    }
    
    private String formatDeadline(LocalDateTime deadline) {
        if (deadline == null) return "N/A";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy   hh:mm a");
        return deadline.format(formatter);
    }
    
    private void showResolverReport() {
        Map<String, Double> report = ComplaintService.getResolverPerformanceReport();
        StringBuilder sb = new StringBuilder();
        sb.append("Resolver Performance Report\n");
        sb.append("===========================\n\n");
        for (Map.Entry<String, Double> entry : report.entrySet()) {
            double avgTime = entry.getValue();
            String timeStr = avgTime == -1 ? "No resolved complaints" : String.format("%.1f hours", avgTime);
            sb.append("Resolver: ").append(entry.getKey()).append("\n");
            sb.append("  Avg Resolution Time: ").append(timeStr).append("\n\n");
        }
        reportArea = new JTextArea(sb.toString());
        reportArea.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(reportArea), "Resolver Report", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showStatistics() {
        Map<String, Long> stats = new Manager(managerId, "", "").viewComplaintStatistics();
        StringBuilder sb = new StringBuilder();
        sb.append("Complaint Statistics\n");
        sb.append("====================\n\n");
        for (Map.Entry<String, Long> entry : stats.entrySet()) {
            sb.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Statistics", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showAddResolverDialog() {
        JTextField idField = new JTextField(10);
        JTextField nameField = new JTextField(10);
        JPasswordField passField = new JPasswordField(10);
        JComboBox<String> expertiseCombo = new JComboBox<>(new String[]{"IT", "Academic", "Administrative", "Infrastructure", "Library"});
        
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.add(new JLabel("Resolver ID:"));
        panel.add(idField);
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Password:"));
        panel.add(passField);
        panel.add(new JLabel("Expertise:"));
        panel.add(expertiseCombo);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Resolver", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                Manager tempManager = new Manager(managerId, "", "");
                tempManager.addResolver(idField.getText().trim(), nameField.getText().trim(), new String(passField.getPassword()), (String) expertiseCombo.getSelectedItem());
                JOptionPane.showMessageDialog(this, "Resolver added successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }
    
    private void logout() {
        parent.showLogin();
        parent.getContentPane().remove(this);
    }
}