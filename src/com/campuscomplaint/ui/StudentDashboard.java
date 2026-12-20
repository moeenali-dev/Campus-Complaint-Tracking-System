package com.campuscomplaint.ui;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import com.campuscomplaint.model.*;
import com.campuscomplaint.service.ComplaintService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentDashboard extends JPanel {
    private MainFrame parent;
    private String userId;
    private String userName;
    private JTable complaintTable;
    private DefaultTableModel tableModel;
    
    public StudentDashboard(MainFrame parent, String userId, String userName) {
        this.parent = parent;
        this.userId = userId;
        this.userName = userName;
        setLayout(new BorderLayout());
        setBackground(ColorScheme.BACKGROUND);
        
        TopStripPanel topStrip = new TopStripPanel("Student Dashboard");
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
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));
        panel.setBackground(ColorScheme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JButton submitBtn = new JButton("Submit Complaint");
        JButton refreshBtn = new JButton("Refresh");
        JButton feedbackBtn = new JButton("Give Feedback");
        JButton notifBtn = new JButton("Notifications");
        
        ColorScheme.styleButton(submitBtn);
        ColorScheme.styleButton(refreshBtn);
        ColorScheme.styleButton(feedbackBtn);
        ColorScheme.styleButton(notifBtn);
        
        submitBtn.addActionListener(e -> new SubmitComplaintDialog(parent, userId, this::loadComplaints).setVisible(true));
        refreshBtn.addActionListener(e -> loadComplaints());
        feedbackBtn.addActionListener(e -> showFeedbackDialog());
        notifBtn.addActionListener(e -> showNotifications());
        
        panel.add(submitBtn);
        panel.add(refreshBtn);
        panel.add(feedbackBtn);
        panel.add(notifBtn);
        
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
        
        String[] columns = {"ID", "Category", "Title", "Status", "Deadline", "Resolver", "Feedback"};
        tableModel = new DefaultTableModel(columns, 0);
        complaintTable = new JTable(tableModel);
        ColorScheme.styleTableHeader(complaintTable);
        ColorScheme.styleTable(complaintTable);
        
        JScrollPane scrollPane = new JScrollPane(complaintTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private String formatDeadline(LocalDateTime deadline) {
        if (deadline == null) return "N/A";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy   hh:mm a");
        return deadline.format(formatter);
    }
    
    private void loadComplaints() {
        tableModel.setRowCount(0);
        List<Complaint> complaints = ComplaintService.getComplaintsByUser(userId);
        for (Complaint c : complaints) {
            String status = c.getStatusPercent() + "%";
            if (c.getStatusPercent() == 100) status = "Resolved";
            String deadline = formatDeadline(c.getDeadline());
            String feedback = c.getFeedback() == -1 ? "Pending" : c.getFeedback() + "%";
            tableModel.addRow(new Object[]{
                c.getComplaintId(), c.getCategory().getCategoryType(), c.getTitle(),
                status, deadline, c.getResolverId(), feedback
            });
        }
    }
    
    private void showFeedbackDialog() {
        int row = complaintTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a complaint first");
            return;
        }
        
        String complaintId = (String) tableModel.getValueAt(row, 0);
        String status = (String) tableModel.getValueAt(row, 3);
        
        // Check if complaint is resolved
        if (!status.equals("Resolved") && !status.equals("100%")) {
            JOptionPane.showMessageDialog(this, "Cannot give feedback. Complaint not resolved yet!\nCurrent status: " + status);
            return;
        }
        
        // Pass loadComplaints as callback to auto-refresh after feedback
        FeedbackDialog dialog = new FeedbackDialog(parent, complaintId, userId, () -> {
            loadComplaints();
            JOptionPane.showMessageDialog(this, "Feedback submitted and table refreshed!");
        });
        dialog.setVisible(true);
    }
    
    private void showNotifications() {
        new NotificationPanel(parent, userId).setVisible(true);
    }
    
    private void logout() {
        parent.showLogin();
        parent.getContentPane().remove(this);
    }
}