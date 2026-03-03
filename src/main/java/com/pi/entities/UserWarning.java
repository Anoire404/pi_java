package com.pi.entities;

import java.time.LocalDateTime;

public class UserWarning {
    private int id;
    private int userId;
    private int warningCount;
    private boolean isBlocked;
    private LocalDateTime lastWarningAt;
    private LocalDateTime blockedAt;
    
    public UserWarning() {}
    
    public UserWarning(int userId) {
        this.userId = userId;
        this.warningCount = 0;
        this.isBlocked = false;
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public int getWarningCount() {
        return warningCount;
    }
    
    public void setWarningCount(int warningCount) {
        this.warningCount = warningCount;
    }
    
    public boolean isBlocked() {
        return isBlocked;
    }
    
    public void setBlocked(boolean blocked) {
        isBlocked = blocked;
    }
    
    public LocalDateTime getLastWarningAt() {
        return lastWarningAt;
    }
    
    public void setLastWarningAt(LocalDateTime lastWarningAt) {
        this.lastWarningAt = lastWarningAt;
    }
    
    public LocalDateTime getBlockedAt() {
        return blockedAt;
    }
    
    public void setBlockedAt(LocalDateTime blockedAt) {
        this.blockedAt = blockedAt;
    }
    
    public void incrementWarning() {
        this.warningCount++;
        this.lastWarningAt = LocalDateTime.now();
        
        if (this.warningCount >= 3) {
            this.isBlocked = true;
            this.blockedAt = LocalDateTime.now();
        }
    }
}
