package com.campuscomplaint.service;

import com.campuscomplaint.model.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class ComplaintService {
    private ComplaintService() {}

    public static void submitComplaint(Complaint complaint) {
        try {
            assignResolver(complaint);
            List<Complaint> all = FileHandler.readComplaints();
            all.add(complaint);
            FileHandler.writeComplaints(all);
            FileHandler.addNotification(complaint.getResolverId(), "New complaint assigned: " + complaint.getComplaintId());
            FileHandler.addNotification(complaint.getUserId(), "Your complaint submitted: " + complaint.getComplaintId());
        } catch (Exception e) {
            throw new RuntimeException("Failed to submit complaint: " + e.getMessage(), e);
        }
    }

    private static void assignResolver(Complaint complaint) {
        Resolver best = getBestResolver(complaint.getCategory());
        if (best != null) {
            complaint.setResolverId(best.getUserId());
        } else {
            complaint.setResolverId("unassigned");
        }
    }

    private static Resolver getBestResolver(ComplaintCategory category) {
        try {
            List<User> users = FileHandler.readUsers();
            List<Resolver> resolvers = users.stream()
                .filter(u -> u instanceof Resolver)
                .map(u -> (Resolver) u)
                .filter(r -> r.canHandle(category))
                .collect(Collectors.toList());
            if (resolvers.isEmpty()) return null;
            Resolver best = resolvers.get(0);
            int minPending = countPendingComplaints(best.getUserId());
            for (Resolver r : resolvers) {
                int pending = countPendingComplaints(r.getUserId());
                if (pending < minPending) {
                    minPending = pending;
                    best = r;
                }
            }
            return best;
        } catch (Exception e) {
            throw new RuntimeException("Error finding best resolver: " + e.getMessage(), e);
        }
    }

    private static int countPendingComplaints(String resolverId) {
        List<Complaint> all = FileHandler.readComplaints();
        return (int) all.stream()
            .filter(c -> c.getResolverId().equals(resolverId))
            .filter(c -> c.getStatusPercent() < 100)
            .count();
    }

    public static void updateComplaintStatus(String complaintId, int newStatus, String resolverId) {
        try {
            List<Complaint> complaints = FileHandler.readComplaints();
            boolean found = false;
            for (Complaint c : complaints) {
                if (c.getComplaintId().equals(complaintId)) {
                    if (newStatus > c.getStatusPercent() && 
                        (newStatus == 25 || newStatus == 50 || newStatus == 75 || newStatus == 100)) {
                        
                        c.setStatusPercent(newStatus);
                        
                        if (newStatus == 100) {
                            c.setResolvedTimestamp(LocalDateTime.now());
                        }
                        
                        FileHandler.writeComplaints(complaints);
                        FileHandler.addNotification(c.getUserId(), "Complaint " + complaintId + " status updated to " + newStatus + "%");
                        found = true;
                    } else {
                        throw new IllegalArgumentException("Invalid status transition from " + c.getStatusPercent() + " to " + newStatus);
                    }
                    break;
                }
            }
            if (!found) throw new IllegalArgumentException("Complaint not found: " + complaintId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update status: " + e.getMessage(), e);
        }
    }

    public static List<Complaint> getAllComplaints() {
        try {
            return FileHandler.readComplaints();
        } catch (Exception e) {
            throw new RuntimeException("Failed to read complaints: " + e.getMessage(), e);
        }
    }

    public static List<Complaint> getComplaintsByUser(String userId) {
        return getAllComplaints().stream()
            .filter(c -> c.getUserId().equals(userId))
            .collect(Collectors.toList());
    }

    public static List<Complaint> getComplaintsByResolver(String resolverId) {
        return getAllComplaints().stream()
            .filter(c -> c.getResolverId().equals(resolverId))
            .collect(Collectors.toList());
    }

    public static void giveFeedback(String complaintId, int feedbackPercentage, String userId) {
        List<Complaint> complaints = FileHandler.readComplaints();
        for (Complaint c : complaints) {
            if (c.getComplaintId().equals(complaintId) && c.getUserId().equals(userId)) {
                if (c.getStatusPercent() == 100) {
                    c.setFeedback(feedbackPercentage);
                    FileHandler.writeComplaints(complaints);
                    FileHandler.addNotification(c.getResolverId(), "Feedback received for complaint " + complaintId);
                    return;
                } else {
                    throw new IllegalStateException("Complaint not resolved yet");
                }
            }
        }
        throw new IllegalArgumentException("Complaint not found or not owned by user");
    }

    public static double getAverageResolutionTimeForResolver(String resolverId) {
        List<Complaint> resolved = getComplaintsByResolver(resolverId).stream()
            .filter(c -> c.getStatusPercent() == 100)
            .collect(Collectors.toList());
        if (resolved.isEmpty()) return -1;
        long totalMinutes = 0;
        for (Complaint c : resolved) {
            long minutes = getResolutionTimeInMinutes(c);
            if (minutes >= 0) totalMinutes += minutes;
        }
        double avgHours = (double) totalMinutes / resolved.size() / 60.0;
        return Math.round(avgHours * 10.0) / 10.0;
    }

    private static long getResolutionTimeInMinutes(Complaint c) {
        if (c.getStatusPercent() == 100 && c.getResolvedTimestamp() != null) {
            return java.time.Duration.between(c.getTimestamp(), c.getResolvedTimestamp()).toMinutes();
        }
        return -1;
    }

    public static double getAverageFeedbackForResolver(String resolverId) {
        List<Complaint> withFeedback = getComplaintsByResolver(resolverId).stream()
            .filter(c -> c.getStatusPercent() == 100 && c.getFeedback() != -1)
            .collect(Collectors.toList());
        if (withFeedback.isEmpty()) return -1;
        double sum = withFeedback.stream().mapToInt(Complaint::getFeedback).sum();
        return sum / withFeedback.size();
    }

    public static Map<String, Double> getResolverPerformanceReport() {
        List<User> users = FileHandler.readUsers();
        Map<String, Double> report = new HashMap<>();
        for (User u : users) {
            if (u instanceof Resolver) {
                String id = u.getUserId();
                double avgTime = getAverageResolutionTimeForResolver(id);
                report.put(id, avgTime);
            }
        }
        return report;
    }
}