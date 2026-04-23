package edu.univ.erp.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import edu.univ.erp.data.DatabaseFactory;

public class StudentService {
    public List<String[]> getAvailableSections() {
        List<String[]> list = new ArrayList<>();
        
        String sql = "SELECT s.section_id, s.course_code, c.title, c.credits, i.department, s.day_time, s.room, s.capacity, " +
                     "(s.capacity - (SELECT COUNT(*) FROM enrollments e WHERE e.section_id = s.section_id)) AS seats_left " +
                     "FROM sections s " +
                     "JOIN courses c ON s.course_code = c.course_code " +
                     "JOIN instructors i ON s.instructor_id = i.user_id";
                     
        try (Connection conn = DatabaseFactory.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                int capacity = rs.getInt("capacity");
                int left = rs.getInt("seats_left");
                String seatDisplay = (left <= 0 ? "FULL" : left + " / " + capacity);

                list.add(new String[]{
                    String.valueOf(rs.getInt("section_id")), 
                    rs.getString("course_code"),
                    rs.getString("title"),
                    String.valueOf(rs.getInt("credits")),
                    rs.getString("department"),
                    rs.getString("day_time"),
                    rs.getString("room"),
                    seatDisplay
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    public String register(int userId, int sectionId) {
        
        if (new AdminService().isMaintenanceMode()) {
            return "MAINTENANCE MODE IS ON. Registration is closed.";
        }

        Connection conn = null;
        try {
            conn = DatabaseFactory.getErpConnection();
            
            String checkSql = "SELECT enrollment_id FROM enrollments WHERE student_id = ? AND section_id = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, userId);
                checkStmt.setInt(2, sectionId);
                if (checkStmt.executeQuery().next()) {
                    return "You are already registered for this section.";
                }
            }
            String capSql = "SELECT capacity, (SELECT COUNT(*) FROM enrollments WHERE section_id = ?) as current_count " +
                            "FROM sections WHERE section_id = ?";
            try (PreparedStatement capStmt = conn.prepareStatement(capSql)) {
                capStmt.setInt(1, sectionId);
                capStmt.setInt(2, sectionId);
                ResultSet rs = capStmt.executeQuery();
                if (rs.next()) {
                    int capacity = rs.getInt("capacity");
                    int current = rs.getInt("current_count");
                    if (current >= capacity) {
                        return "Registration Failed: Class is Full (" + current + "/" + capacity + ")";
                    }
                }
            }
            String insertSql = "INSERT INTO enrollments (student_id, section_id, status) VALUES (?, ?, 'ENROLLED')";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setInt(1, userId);
                insertStmt.setInt(2, sectionId);
                insertStmt.executeUpdate();
                return "Success";
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Database Error: " + e.getMessage();
        }
    }
    public List<String[]> getMyRegistrations(int userId) {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT s.section_id, s.course_code, c.title, s.day_time, s.room, i.department " +
                     "FROM enrollments e " +
                     "JOIN sections s ON e.section_id = s.section_id " +
                     "JOIN courses c ON s.course_code = c.course_code " +
                     "JOIN instructors i ON s.instructor_id = i.user_id " +
                     "WHERE e.student_id = ?";
                     
        try (Connection conn = DatabaseFactory.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                list.add(new String[]{
                    String.valueOf(rs.getInt("section_id")),
                    rs.getString("course_code"),
                    rs.getString("title"),
                    rs.getString("day_time"),
                    rs.getString("room"),
                    rs.getString("department")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    // 4. Drop a Section (UPDATED with Friendly Message Logic)
    public String dropCourse(int userId, int sectionId) {
        if (new AdminService().isMaintenanceMode()) return "MAINTENANCE MODE IS ON. Drops are disabled.";

        try (Connection conn = DatabaseFactory.getErpConnection()) {
            
            // A. Find Enrollment ID and Check Deadline
            int enrollmentId = -1;
            String checkSql = "SELECT enrollment_id, drop_deadline FROM sections s " +
                              "JOIN enrollments e ON s.section_id = e.section_id " +
                              "WHERE e.student_id = ? AND e.section_id = ?";
                              
            try (PreparedStatement stmt = conn.prepareStatement(checkSql)) {
                stmt.setInt(1, userId);
                stmt.setInt(2, sectionId);
                ResultSet rs = stmt.executeQuery();
                
                if (rs.next()) {
                    enrollmentId = rs.getInt("enrollment_id");
                    java.sql.Date dbDate = rs.getDate("drop_deadline");
                    if (dbDate != null) {
                        java.time.LocalDate deadline = dbDate.toLocalDate();
                        if (java.time.LocalDate.now().isAfter(deadline)) {
                            return "❌ Drop Failed: Deadline passed (" + deadline + ")";
                        }
                    }
                } else {
                    return "Error: You are not enrolled in this course.";
                }
            }

            // B. CHECK FOR GRADES (The Fix!)
            String gradeCheck = "SELECT count(*) FROM grades WHERE enrollment_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(gradeCheck)) {
                stmt.setInt(1, enrollmentId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    // Return your custom message here
                    return "Unable to Drop: Grades have already been assigned.\nPlease contact your instructor.";
                }
            }

            // C. Delete Enrollment (Safe to do now)
            String deleteSql = "DELETE FROM enrollments WHERE enrollment_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteSql)) {
                stmt.setInt(1, enrollmentId);
                int rows = stmt.executeUpdate();
                return (rows > 0) ? "Success" : "Error dropping course.";
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Database Error: " + e.getMessage();
        }
    }
    
    public List<String[]> getGrades(int userId) {
        List<String[]> list = new ArrayList<>();
        
        String sql = "SELECT c.course_code, c.title, g.component, g.score, gs.max_marks, gs.weight_percent " +
                     "FROM grades g " +
                     "JOIN enrollments e ON g.enrollment_id = e.enrollment_id " +
                     "JOIN sections s ON e.section_id = s.section_id " +
                     "JOIN courses c ON s.course_code = c.course_code " +
                     "LEFT JOIN grading_schemes gs ON s.section_id = gs.section_id AND g.component = gs.component " +
                     "WHERE e.student_id = ? " +
                     "ORDER BY c.course_code, g.component";
                     
        try (Connection conn = DatabaseFactory.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("course_code"),
                    rs.getString("title"),
                    rs.getString("component"),
                    String.valueOf(rs.getDouble("score")),
                    String.valueOf(rs.getInt("max_marks")),
                    String.valueOf(rs.getInt("weight_percent")) 
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}