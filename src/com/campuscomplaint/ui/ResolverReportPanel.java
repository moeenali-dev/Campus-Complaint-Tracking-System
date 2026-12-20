package com.campuscomplaint.ui;

import com.campuscomplaint.service.ComplaintService;
import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class ResolverReportPanel extends JDialog {
    public ResolverReportPanel(JFrame parent) {
        super(parent, "Resolver Performance Report", true);
        setSize(500, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        
        JTextArea reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        Map<String, Double> report = ComplaintService.getResolverPerformanceReport();
        StringBuilder sb = new StringBuilder();
        sb.append("RESOLVER PERFORMANCE REPORT\n");
        sb.append("==========================\n\n");
        
        for (Map.Entry<String, Double> entry : report.entrySet()) {
            double avgTime = entry.getValue();
            String timeStr = avgTime == -1 ? "No resolved complaints" : String.format("%.1f hours", avgTime);
            sb.append("Resolver ID: ").append(entry.getKey()).append("\n");
            sb.append("  Average Resolution Time: ").append(timeStr).append("\n");
            sb.append("  Status: ").append(avgTime != -1 && avgTime <= 24 ? "✅ Good" : "⚠️ Needs Improvement").append("\n\n");
        }
        
        reportArea.setText(sb.toString());
        add(new JScrollPane(reportArea), BorderLayout.CENTER);
        
        JButton closeBtn = new JButton("Close");
        ColorScheme.styleButton(closeBtn);
        closeBtn.addActionListener(e -> dispose());
        add(closeBtn, BorderLayout.SOUTH);
    }
}