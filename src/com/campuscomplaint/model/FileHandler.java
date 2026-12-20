package com.campuscomplaint.model;

import com.campuscomplaint.model.*;
import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {
    private static final String USERS_FILE = "data/users.txt";
    private static final String COMPLAINTS_FILE = "data/complaints.txt";
    private static final String NOTIFICATIONS_FILE = "data/notifications.txt";

    private FileHandler() {}

    public static List<User> readUsers() {
        List<User> users = new ArrayList<>();
        File file = new File(USERS_FILE);
        if (!file.exists()) return users;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 4) continue;

                String id = parts[0].trim();
                String name = parts[1].trim();
                String pass = parts[2].trim();
                String role = parts[3].trim();

                switch (role.toUpperCase()) {
                    case "STUDENT":
                        if (parts.length >= 6) {
                            users.add(new Student(id, name, pass, parts[4].trim(), Integer.parseInt(parts[5].trim())));
                        }
                        break;
                    case "PROFESSOR":
                        if (parts.length >= 6) {
                            users.add(new Professor(id, name, pass, parts[4].trim(), parts[5].trim()));
                        }
                        break;
                    case "STAFF":
                        if (parts.length >= 5) {
                            users.add(new StaffMember(id, name, pass, parts[4].trim()));
                        }
                        break;
                    case "MANAGER":
                        users.add(new Manager(id, name, pass));
                        break;
                    case "RESOLVER":
                        ComplaintCategory specialCat = null;
                        if (parts.length >= 5 && !parts[4].trim().equalsIgnoreCase("General")) {
                            specialCat = instantiateCategoryFromString(parts[4].trim());
                        }
                        users.add(new Resolver(id, name, pass, specialCat));
                        break;
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading users: " + e.getMessage());
        }
        return users;
    }

    public static void writeUsers(List<User> users) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (User u : users) {
                pw.println(u.fileFormat());
            }
        } catch (IOException e) {
            System.err.println("Error writing users: " + e.getMessage());
        }
    }

    public static void addNotification(String userId, String message) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(NOTIFICATIONS_FILE, true))) {
            pw.println(userId + "," + message.replace(",", ";") + "," + LocalDateTime.now());
        } catch (IOException e) {
            System.err.println("Error writing notification: " + e.getMessage());
        }
    }

    public static List<String> getNotifications(String userId) {
        List<String> userNotifications = new ArrayList<>();
        File file = new File(NOTIFICATIONS_FILE);
        if (!file.exists()) return userNotifications;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", 3);
                if (parts.length >= 3 && parts[0].equals(userId)) {
                    userNotifications.add(parts[1] + " [" + parts[2] + "]");
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading notifications: " + e.getMessage());
        }
        return userNotifications;
    }

    public static List<Complaint> readComplaints() {
        List<Complaint> complaints = new ArrayList<>();
        File file = new File(COMPLAINTS_FILE);
        if (!file.exists()) return complaints;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length < 13) continue;

                String complaintId = parts[0].trim();
                String userId = parts[1].trim();
                ComplaintCategory category = instantiateCategoryFromString(parts[2].trim());
                int urgency = Integer.parseInt(parts[3].trim());
                int statusPercent = Integer.parseInt(parts[4].trim());
                String resolverId = parts[5].trim();
                String title = parts[6].trim();
                String desc = parts[7].trim();
                int feedback = Integer.parseInt(parts[8].trim());
                LocalDateTime timestamp = LocalDateTime.parse(parts[9].trim());
                LocalDateTime deadline = LocalDateTime.parse(parts[10].trim());
                String imgPath = parts[11].trim().equalsIgnoreCase("null") ? null : parts[11].trim();
                LocalDateTime resolvedTimestamp = parts.length > 12 && !parts[12].trim().equals("null") ? LocalDateTime.parse(parts[12].trim()) : null;

                Complaint complaint = new Complaint(complaintId, userId, category, title, desc, urgency);
                complaint.setStatusPercent(statusPercent);
                complaint.setResolverId(resolverId);
                if (statusPercent == 100 && feedback >= 0 && feedback <= 100) {
                    try {
                        complaint.setFeedback(feedback);
                    } catch (IllegalStateException e) {}
                }
                complaint.setTimestamp(timestamp);
                complaint.setDeadline(deadline);
                complaint.setResolvedTimestamp(resolvedTimestamp);
                if (imgPath != null) complaint.setImagePath(imgPath);
                complaints.add(complaint);
            }
        } catch (IOException e) {
            System.err.println("Error reading complaints: " + e.getMessage());
        }
        return complaints;
    }

    public static void writeComplaints(List<Complaint> complaints) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(COMPLAINTS_FILE))) {
            for (Complaint c : complaints) {
                String img = (c.getImagePath() == null) ? "null" : c.getImagePath();
                String resolved = (c.getResolvedTimestamp() == null) ? "null" : c.getResolvedTimestamp().toString();
                pw.println(c.getComplaintId() + "|" + c.getUserId() + "|" + c.getCategory().getCategoryType() + "|" +
                           c.getUrgencyLevel() + "|" + c.getStatusPercent() + "|" + c.getResolverId() + "|" +
                           c.getTitle() + "|" + c.getDescription() + "|" + c.getFeedback() + "|" +
                           c.getTimestamp() + "|" + c.getDeadline() + "|" + img + "|" + resolved);
            }
        } catch (IOException e) {
            System.err.println("Error writing complaints: " + e.getMessage());
        }
    }

    private static ComplaintCategory instantiateCategoryFromString(String type) {
        switch (type.toUpperCase()) {
            case "ACADEMIC": return new AcademicCategory();
            case "ADMINISTRATIVE": return new AdministrativeCategory();
            case "IT": return new ITCategory();
            case "INFRASTRUCTURE": return new InfrastructureCategory();
            case "LIBRARY": return new LibraryCategory();
            default: return new AcademicCategory();
        }
    }
}