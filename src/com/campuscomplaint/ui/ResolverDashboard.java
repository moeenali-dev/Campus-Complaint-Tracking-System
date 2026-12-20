package com.campuscomplaint.ui;
import java.time.LocalDateTime;
import com.campuscomplaint.model.*;
import com.campuscomplaint.service.ComplaintService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ResolverDashboard extends JPanel {
    private MainFrame parent;
    private String resolverId;
    private JTable complaintTable;
    private DefaultTableModel tableModel;
    private JButton btn25, btn50, btn75, btn100;
    private String selectedComplaintId;
    
    public ResolverDashboard(MainFrame parent, String resolverId, String name) {
        this.parent = parent;
        this.resolverId = resolverId;
        setLayout(new BorderLayout());
        setBackground(ColorScheme.BACKGROUND);
        
        TopStripPanel topStrip = new TopStripPanel("Resolver Dashboard - " + name);
        add(topStrip, BorderLayout.NORTH);
        
        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.WEST);
        
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);
        
        JButton logoutBtn = new JButton("Logout");
        ColorScheme.styleButton(logoutBtn);
        logoutBtn.addActionListener(e -> logout());
        add(logoutBtn, BorderLayout.SOUTH);
        
        loadComplaints();
        updateStatusButtons();
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
        panel.setBackground(ColorScheme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JButton refreshBtn = new JButton("Refresh");
        btn25 = new JButton("25% - Read");
        btn50 = new JButton("50% - In Progress");
        btn75 = new JButton("75% - Near Completion");
        btn100 = new JButton("100% - Resolved");
        
        ColorScheme.styleButton(refreshBtn);
        ColorScheme.styleButton(btn25);
        ColorScheme.styleButton(btn50);
        ColorScheme.styleButton(btn75);
        ColorScheme.styleButton(btn100);
        
        refreshBtn.addActionListener(e -> loadComplaints());
        btn25.addActionListener(e -> updateStatus(25));
        btn50.addActionListener(e -> updateStatus(50));
        btn75.addActionListener(e -> updateStatus(75));
        btn100.addActionListener(e -> updateStatus(100));
        
        panel.add(refreshBtn);
        panel.add(btn25);
        panel.add(btn50);
        panel.add(btn75);
        panel.add(btn100);
        
        return panel;
    }
    
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel("Assigned Complaints");
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(ColorScheme.PRIMARY_DARK);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Category", "Title", "Current Status", "Deadline"};
        tableModel = new DefaultTableModel(columns, 0);
        complaintTable = new JTable(tableModel);
        ColorScheme.styleTableHeader(complaintTable);
        ColorScheme.styleTable(complaintTable);
        
        complaintTable.getSelectionModel().addListSelectionListener(e -> {
            int row = complaintTable.getSelectedRow();
            if (row != -1) {
                selectedComplaintId = (String) tableModel.getValueAt(row, 0);
                updateStatusButtons();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(complaintTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }

    private String formatDeadline(LocalDateTime deadline) {
    if (deadline == null) return "N/A";
    java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy   hh:mm a");
    return deadline.format(formatter);
}
    
    private void loadComplaints() {
        tableModel.setRowCount(0);
        List<Complaint> complaints = ComplaintService.getComplaintsByResolver(resolverId);
        for (Complaint c : complaints) {
            if (c.getStatusPercent() < 100) {
                String deadline = formatDeadline(c.getDeadline());
                tableModel.addRow(new Object[]{
                    c.getComplaintId(), c.getCategory().getCategoryType(), c.getTitle(),
                    c.getStatusPercent() + "%", deadline
                });
            }
        }
    }
    
    private void updateStatusButtons() {
        if (selectedComplaintId == null) return;
        List<Complaint> complaints = ComplaintService.getComplaintsByResolver(resolverId);
        int currentStatus = 0;
        for (Complaint c : complaints) {
            if (c.getComplaintId().equals(selectedComplaintId)) {
                currentStatus = c.getStatusPercent();
                break;
            }
        }
        btn25.setEnabled(currentStatus == 0);
        btn50.setEnabled(currentStatus == 25);
        btn75.setEnabled(currentStatus == 50);
        btn100.setEnabled(currentStatus == 75);
    }
    
    private void updateStatus(int newStatus) {
        if (selectedComplaintId == null) return;
        try {
            ComplaintService.updateComplaintStatus(selectedComplaintId, newStatus, resolverId);
            JOptionPane.showMessageDialog(this, "Status updated to " + newStatus + "%");
            loadComplaints();
            updateStatusButtons();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
    
    private void logout() {
        parent.showLogin();
        parent.getContentPane().remove(this);
    }
}