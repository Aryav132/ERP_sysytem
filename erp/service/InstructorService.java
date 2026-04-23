package edu.univ.erp.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import edu.univ.erp.data.DatabaseFactory;

public class InstructorService {
    public Map<Integer, String> getMySectionsMap(int instructorId) {
        Map<Integer, String> sections = new LinkedHashMap<>();
        String sql = "SELECT section_id, course_code, day_time FROM sections WHERE instructor_id = ?";
        
        try (Connection conn = DatabaseFactory.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, instructorId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("section_id");
                String label = rs.getString("course_code") + " (" + rs.getString("day_time") + ")";
                sections.put(id, label);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sections;
    }

    public List<String[]> getStudentsInSection(int sectionId) {
        List<String[]> students = new ArrayList<>();
        String sql = "SELECT e.enrollment_id, s.roll_no, s.program, ua.username " +
                     "FROM enrollments e " +
                     "JOIN students s ON e.student_id = s.user_id " +
                     "JOIN auth_db.users_auth ua ON s.user_id = ua.user_id " +
                     "WHERE e.section_id = ?";
        
        try (Connection conn = DatabaseFactory.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                students.add(new String[]{
                    String.valueOf(rs.getInt("enrollment_id")),
                    rs.getString("roll_no"),
                    rs.getString("username"),
                    rs.getString("program")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return students;
    }

    public String addGrade(int enrollmentId, String component, double score) {
        if (new AdminService().isMaintenanceMode()) return "MAINTENANCE";

        try (Connection conn = DatabaseFactory.getErpConnection()) {
            String checkSql = "SELECT grade_id FROM grades WHERE enrollment_id = ? AND component = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, enrollmentId);
                checkStmt.setString(2, component);
                if (checkStmt.executeQuery().next()) {
                    String updateSql = "UPDATE grades SET score = ? WHERE enrollment_id = ? AND component = ?";
                    try (PreparedStatement upStmt = conn.prepareStatement(updateSql)) {
                        upStmt.setDouble(1, score);
                        upStmt.setInt(2, enrollmentId);
                        upStmt.setString(3, component);
                        upStmt.executeUpdate();
                    }
                } else {
                    String insertSql = "INSERT INTO grades (enrollment_id, component, score) VALUES (?, ?, ?)";
                    try (PreparedStatement inStmt = conn.prepareStatement(insertSql)) {
                        inStmt.setInt(1, enrollmentId);
                        inStmt.setString(2, component);
                        inStmt.setDouble(3, score);
                        inStmt.executeUpdate();
                    }
                }
            }
            return "Success";
        } catch (Exception e) {
            e.printStackTrace();
            return "Database Error";
        }
    }
    public String saveGradingScheme(int sectionId, int[] weights, int[] maxMarks) {
        if (new AdminService().isMaintenanceMode()) return "MAINTENANCE MODE IS ON.";

        String[] components = {"Midsem", "Endsem", "Quizzes", "Assignments"};
        int totalWeight = 0;
        for (int w : weights) totalWeight += w;
        if (totalWeight != 100) return "Error: Total weight must be 100%.";

        try (Connection conn = DatabaseFactory.getErpConnection()) {
            conn.setAutoCommit(false);
            
            // Delete old
            try (PreparedStatement delStmt = conn.prepareStatement("DELETE FROM grading_schemes WHERE section_id = ?")) {
                delStmt.setInt(1, sectionId);
                delStmt.executeUpdate();
            }
            
            // Insert new
            String insertSql = "INSERT INTO grading_schemes (section_id, component, weight_percent, max_marks) VALUES (?, ?, ?, ?)";
            try (PreparedStatement insStmt = conn.prepareStatement(insertSql)) {
                for (int i = 0; i < components.length; i++) {
                    insStmt.setInt(1, sectionId);
                    insStmt.setString(2, components[i]);
                    insStmt.setInt(3, weights[i]);
                    insStmt.setInt(4, maxMarks[i]);
                    insStmt.addBatch();
                }
                insStmt.executeBatch();
            }
            conn.commit();
            return "Success";
        } catch (Exception e) {
            e.printStackTrace();
            return "Database Error";
        }
    }

    public Map<String, Integer> getSectionScheme(int sectionId) {
        Map<String, Integer> scheme = new LinkedHashMap<>();
        String sql = "SELECT component, max_marks FROM grading_schemes WHERE section_id = ?";
        try (Connection conn = DatabaseFactory.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) scheme.put(rs.getString("component"), rs.getInt("max_marks"));
        } catch (Exception e) { e.printStackTrace(); }
        return scheme;
    }

    public String getClassStats(int sectionId) {
        StringBuilder stats = new StringBuilder();
        
        String sql = "SELECT g.component, AVG(g.score) as avg_score, MAX(g.score) as max_score, gs.max_marks " +
                     "FROM grades g " +
                     "JOIN enrollments e ON g.enrollment_id = e.enrollment_id " +
                     "LEFT JOIN grading_schemes gs ON e.section_id = gs.section_id AND g.component = gs.component " +
                     "WHERE e.section_id = ? " +
                     "GROUP BY g.component, gs.max_marks";

        try (Connection conn = DatabaseFactory.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            stats.append(String.format("%-20s | %-15s | %-10s\n", "Component", "Average", "Highest"));
            stats.append("-----------------------------------------------------\n");
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                String comp = rs.getString("component");
                double avg = rs.getDouble("avg_score");
                double max = rs.getDouble("max_score");
                int total = rs.getInt("max_marks");
                
                stats.append(String.format("%-20s | %5.1f / %-3d   | %5.1f\n", comp, avg, total, max));
            }
            
            if (!hasData) return "No grades entered yet.";
            
        } catch (Exception e) {
            e.printStackTrace();
            return "Error calculating stats: " + e.getMessage();
        }
        return stats.toString();
    }

    public List<String> getGradebookForCSV(int sectionId) {
        List<String> lines = new ArrayList<>();
        lines.add("Roll No,Name,Component,Score,Max Marks");

        String sql = "SELECT s.roll_no, ua.username, g.component, g.score, gs.max_marks " +
                     "FROM grades g " +
                     "JOIN enrollments e ON g.enrollment_id = e.enrollment_id " +
                     "JOIN students s ON e.student_id = s.user_id " +
                     "JOIN auth_db.users_auth ua ON s.user_id = ua.user_id " +
                     "LEFT JOIN grading_schemes gs ON e.section_id = gs.section_id AND g.component = gs.component " +
                     "WHERE e.section_id = ? " +
                     "ORDER BY s.roll_no, g.component";

        try (Connection conn = DatabaseFactory.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                lines.add(rs.getString("roll_no") + "," +
                          rs.getString("username") + "," +
                          rs.getString("component") + "," +
                          rs.getDouble("score") + "," +
                          rs.getInt("max_marks"));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return lines;
    }
}