package com.pi.entity;

import com.pi.entities.UserWarning;
import com.pi.utils.mydatabase;

import java.sql.*;
import java.time.LocalDateTime;

public class UserWarningService {
    
    private final Connection con;
    
    public UserWarningService() {
        con = mydatabase.getInstance().getConnection();
        createTableIfNotExists();
    }
    
    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS user_warnings (" +
                     "id INT AUTO_INCREMENT PRIMARY KEY, " +
                     "user_id INT NOT NULL UNIQUE, " +
                     "warning_count INT DEFAULT 0, " +
                     "is_blocked BOOLEAN DEFAULT FALSE, " +
                     "last_warning_at TIMESTAMP NULL, " +
                     "blocked_at TIMESTAMP NULL, " +
                     "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                     ")";
        
        try (Statement stmt = con.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Erreur création table user_warnings: " + e.getMessage());
        }
    }
    
    public UserWarning getWarningByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM user_warnings WHERE user_id = ?";
        
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapWarning(rs);
                }
            }
        }
        
        return null;
    }
    
    public void addWarning(int userId) throws SQLException {
        UserWarning warning = getWarningByUserId(userId);
        
        if (warning == null) {
            // Créer un nouveau warning
            String sql = "INSERT INTO user_warnings (user_id, warning_count, last_warning_at) VALUES (?, 1, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                ps.executeUpdate();
            }
        } else {
            // Incrémenter le warning existant
            warning.incrementWarning();
            updateWarning(warning);
        }
    }
    
    private void updateWarning(UserWarning warning) throws SQLException {
        String sql = "UPDATE user_warnings SET warning_count = ?, is_blocked = ?, " +
                     "last_warning_at = ?, blocked_at = ? WHERE user_id = ?";
        
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, warning.getWarningCount());
            ps.setBoolean(2, warning.isBlocked());
            ps.setTimestamp(3, warning.getLastWarningAt() != null ? 
                            Timestamp.valueOf(warning.getLastWarningAt()) : null);
            ps.setTimestamp(4, warning.getBlockedAt() != null ? 
                            Timestamp.valueOf(warning.getBlockedAt()) : null);
            ps.setInt(5, warning.getUserId());
            ps.executeUpdate();
        }
    }
    
    public boolean isUserBlocked(int userId) throws SQLException {
        UserWarning warning = getWarningByUserId(userId);
        return warning != null && warning.isBlocked();
    }
    
    public int getWarningCount(int userId) throws SQLException {
        UserWarning warning = getWarningByUserId(userId);
        return warning != null ? warning.getWarningCount() : 0;
    }
    
    private UserWarning mapWarning(ResultSet rs) throws SQLException {
        UserWarning warning = new UserWarning();
        warning.setId(rs.getInt("id"));
        warning.setUserId(rs.getInt("user_id"));
        warning.setWarningCount(rs.getInt("warning_count"));
        warning.setBlocked(rs.getBoolean("is_blocked"));
        
        Timestamp lastWarning = rs.getTimestamp("last_warning_at");
        if (lastWarning != null) {
            warning.setLastWarningAt(lastWarning.toLocalDateTime());
        }
        
        Timestamp blocked = rs.getTimestamp("blocked_at");
        if (blocked != null) {
            warning.setBlockedAt(blocked.toLocalDateTime());
        }
        
        return warning;
    }
}
