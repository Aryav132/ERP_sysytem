package edu.univ.erp.auth;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import org.mindrot.jbcrypt.BCrypt;

import edu.univ.erp.data.DatabaseFactory;

public class AuthService {
    public String login(String username, String password) {
        try (Connection conn = DatabaseFactory.getAuthConnection()) {
            
            String sql = "SELECT user_id, role, password_hash, failed_attempts, lockout_time FROM users_auth WHERE username = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, username);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    int attempts = rs.getInt("failed_attempts");
                    Timestamp lockoutTime = rs.getTimestamp("lockout_time");

                    if (lockoutTime != null && lockoutTime.toLocalDateTime().isAfter(LocalDateTime.now())) {
                        return "LOCKED";
                    }

                    String dbHash = rs.getString("password_hash");

                    if (BCrypt.checkpw(password, dbHash)) {
                        resetLockout(username);
                        return "SUCCESS:" + rs.getInt("user_id") + ":" + rs.getString("role"); 
                    } else {
                        handleFailedLogin(username, attempts + 1);
                        return "INVALID";
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "INVALID";
    }

    private void resetLockout(String username) {
        try (Connection conn = DatabaseFactory.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement("UPDATE users_auth SET failed_attempts = 0, lockout_time = NULL WHERE username = ?")) {
            stmt.setString(1, username);
            stmt.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleFailedLogin(String username, int newCount) {
        try (Connection conn = DatabaseFactory.getAuthConnection()) {
            if (newCount >= 5) {
                String sql = "UPDATE users_auth SET failed_attempts = ?, lockout_time = ? WHERE username = ?";
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setInt(1, newCount);
                    stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now().plusMinutes(5)));
                    stmt.setString(3, username);
                    stmt.executeUpdate();
                }
            } else {
                String sql = "UPDATE users_auth SET failed_attempts = ? WHERE username = ?";
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setInt(1, newCount);
                    stmt.setString(2, username);
                    stmt.executeUpdate();
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public boolean changePassword(String username, String oldPass, String newPass) {
        try (Connection conn = DatabaseFactory.getAuthConnection()) {
            String sql = "SELECT password_hash FROM users_auth WHERE username = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, username);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    String currentHash = rs.getString("password_hash");
                    if (BCrypt.checkpw(oldPass, currentHash)) {
                        String newHash = BCrypt.hashpw(newPass, BCrypt.gensalt());
                        String updateSql = "UPDATE users_auth SET password_hash = ? WHERE username = ?";
                        try (PreparedStatement up = conn.prepareStatement(updateSql)) {
                            up.setString(1, newHash);
                            up.setString(2, username);
                            up.executeUpdate();
                            return true;
                        }
                    }
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }
}