package com.campuscomplaint.ui;

import com.campuscomplaint.model.FileHandler;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class NotificationPanel extends JDialog {
    private DefaultListModel<String> listModel;
    private JList<String> notificationList;
    private String userId;
    
    public NotificationPanel(JFrame parent, String userId) {
        super(parent, "Notifications", true);
        this.userId = userId;
        setSize(500, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        
        listModel = new DefaultListModel<>();
        notificationList = new JList<>(listModel);
        notificationList.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton refreshBtn = new JButton("Refresh");
        JButton closeBtn = new JButton("Close");
        ColorScheme.styleButton(refreshBtn);
        ColorScheme.styleButton(closeBtn);
        
        refreshBtn.addActionListener(e -> loadNotifications());
        closeBtn.addActionListener(e -> dispose());
        
        buttonPanel.add(refreshBtn);
        buttonPanel.add(closeBtn);
        
        add(new JScrollPane(notificationList), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        loadNotifications();
    }
    
    private void loadNotifications() {
        listModel.clear();
        List<String> notifications = FileHandler.getNotifications(userId);
        for (String notif : notifications) {
            listModel.addElement(notif);
        }
        if (notifications.isEmpty()) {
            listModel.addElement("No notifications");
        }
    }
}