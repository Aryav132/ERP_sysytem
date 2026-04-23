package edu.univ.erp.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

import org.mindrot.jbcrypt.BCrypt;

import edu.univ.erp.data.DatabaseFactory;

public class AdminService {

    public boolean addStudent(String username, String password, String rollNo, String program, int year) {
        Connection authConn = null;
        Connection erpConn = null;
        ResultSet rs = null;

        try {
            authConn = DatabaseFactory.getAuthConnection();
            erpConn = DatabaseFactory.getErpConnection();

            authConn.setAutoCommit(false);
            erpConn.setAutoCommit(false);


            String authSql = "INSERT INTO users_auth (username, role, password_hash) VALUES (?, 'STUDENT', ?)";
            PreparedStatement authStmt = authConn.prepareStatement(authSql, Statement.RETURN_GENERATED_KEYS);
            String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
            authStmt.setString(1, username);
            authStmt.setString(2, hashedPassword);
            authStmt.executeUpdate();

            rs = authStmt.getGeneratedKeys();
            int newUserId = -1;
            if (rs.next()) {
                newUserId = rs.getInt(1);
            }
            if (newUserId == -1) throw new SQLException("Failed to get new User ID");


            String erpSql = "INSERT INTO students (user_id, roll_no, program, year) VALUES (?, ?, ?, ?)";
            PreparedStatement erpStmt = erpConn.prepareStatement(erpSql);
            erpStmt.setInt(1, newUserId);
            erpStmt.setString(2, rollNo);
            erpStmt.setString(3, program);
            erpStmt.setInt(4, year);
            erpStmt.executeUpdate();

            authConn.commit();
            erpConn.commit();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            try { if (authConn != null) authConn.rollback(); } catch (SQLException ex) {}
            try { if (erpConn != null) erpConn.rollback(); } catch (SQLException ex) {}
            return false;
        } finally {
            try { if (authConn != null) authConn.setAutoCommit(true); } catch (SQLException ex) {}
            try { if (erpConn != null) erpConn.setAutoCommit(true); } catch (SQLException ex) {}
            try { if (authConn != null) authConn.close(); } catch (SQLException ex) {}
            try { if (erpConn != null) erpConn.close(); } catch (SQLException ex) {}
        }
    }

    public boolean addInstructor(String username, String password, String department, String designation) {
        Connection authConn = null;
        Connection erpConn = null;
        ResultSet rs = null;

        try {
            authConn = DatabaseFactory.getAuthConnection();
            erpConn = DatabaseFactory.getErpConnection();

            authConn.setAutoCommit(false);
            erpConn.setAutoCommit(false);

            String authSql = "INSERT INTO users_auth (username, role, password_hash) VALUES (?, 'INSTRUCTOR', ?)";
            PreparedStatement authStmt = authConn.prepareStatement(authSql, Statement.RETURN_GENERATED_KEYS);
            String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
            authStmt.setString(1, username);
            authStmt.setString(2, hashedPassword);
            authStmt.executeUpdate();

            rs = authStmt.getGeneratedKeys();
            int newUserId = -1;
            if (rs.next()) {
                newUserId = rs.getInt(1);
            }

            String erpSql = "INSERT INTO instructors (user_id, department, designation) VALUES (?, ?, ?)";
            PreparedStatement erpStmt = erpConn.prepareStatement(erpSql);
            erpStmt.setInt(1, newUserId);
            erpStmt.setString(2, department);
            erpStmt.setString(3, designation);
            erpStmt.executeUpdate();

            authConn.commit();
            erpConn.commit();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            try { if (authConn != null) authConn.rollback(); } catch (SQLException ex) {}
            try { if (erpConn != null) erpConn.rollback(); } catch (SQLException ex) {}
            return false;
        } finally {
             try { if (authConn != null) authConn.close(); } catch (SQLException ex) {}
             try { if (erpConn != null) erpConn.close(); } catch (SQLException ex) {}
        }
    }

    public boolean addAdmin(String username, String password) {
        String sql = "INSERT INTO users_auth (username, role, password_hash) VALUES (?, 'ADMIN', ?)";
        try (Connection conn = DatabaseFactory.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String hash = BCrypt.hashpw(password, BCrypt.gensalt());
            stmt.setString(1, username);
            stmt.setString(2, hash);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean addCourse(String code, String title, int credits, String description) {
        String sql = "INSERT INTO courses (course_code, title, credits, description) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseFactory.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, code);
            stmt.setString(2, title);
            stmt.setInt(3, credits);
            stmt.setString(4, description);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean addSection(String courseCode, int instructorId, String dayTime, String room, int capacity, String term, String deadline) {
        String sql = "INSERT INTO sections (course_code, instructor_id, day_time, room, capacity, term, drop_deadline) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseFactory.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, courseCode);
            stmt.setInt(2, instructorId);
            stmt.setString(3, dayTime);
            stmt.setString(4, room);
            stmt.setInt(5, capacity);
            stmt.setString(6, term);
            
            stmt.setDate(7, java.sql.Date.valueOf(deadline)); 
            
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public Map<Integer, String> getAllInstructors() {
        Map<Integer, String> map = new LinkedHashMap<>();
        String sql = "SELECT u.user_id, u.username FROM auth_db.users_auth u WHERE u.role = 'INSTRUCTOR'";
        try (Connection conn = DatabaseFactory.getAuthConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                map.put(rs.getInt("user_id"), rs.getString("username"));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return map;
    }


    public boolean isMaintenanceMode() {
        String sql = "SELECT setting_value FROM settings WHERE setting_key = 'maintenance_mode'";
        try (Connection conn = DatabaseFactory.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return "true".equalsIgnoreCase(rs.getString("setting_value"));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return false; 
    }

    public void setMaintenanceMode(boolean enable) {
        String sql = "UPDATE settings SET setting_value = ? WHERE setting_key = 'maintenance_mode'";
        try (Connection conn = DatabaseFactory.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, enable ? "true" : "false");
            stmt.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public String getSystemStats() {
        StringBuilder stats = new StringBuilder();
        try (Connection conn = DatabaseFactory.getErpConnection()) {
            stats.append("--- System Statistics ---\n\n");
            
            try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM students")) {
                if (rs.next()) stats.append("Total Students: ").append(rs.getInt(1)).append("\n");
            }
            try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM instructors")) {
                if (rs.next()) stats.append("Total Instructors: ").append(rs.getInt(1)).append("\n");
            }
            try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM courses")) {
                if (rs.next()) stats.append("Total Courses: ").append(rs.getInt(1)).append("\n");
            }
            try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM enrollments")) {
                if (rs.next()) stats.append("Total Enrollments: ").append(rs.getInt(1)).append("\n");
            }
        } catch (Exception e) { return "Error fetching stats."; }
        return stats.toString();
    }
    public boolean backupDatabase() {
        String savePath = "erp_backup.sql"; 

        String[] command = new String[]{
            "/usr/local/mysql/bin/mysqldump", 
            "-u", "root", 
            "-pAryav2005@",
            "erp_db", 
            "-r", savePath
        };

        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.start().waitFor();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean restoreDatabase() {
        String backupFile = "erp_backup.sql";
        
        String[] command = new String[]{
            "/bin/sh", "-c", 
            "/usr/local/mysql/bin/mysql -u root -pAryav2005@ erp_db < " + backupFile
        };

        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.start().waitFor();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}