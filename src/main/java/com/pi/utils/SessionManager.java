package com.pi.utils;

import com.pi.entities.user;

public class SessionManager {
    private static user currentUser;
    private static int currentPartenaireId;
    private static int currentClientId;
    
    // User
    public static void setCurrentUser(user user) {
        currentUser = user;
    }
    
    public static user getCurrentUser() {
        return currentUser;
    }
    
    // Partenaire
    public static void setCurrentPartenaireId(int partenaireId) {
        currentPartenaireId = partenaireId;
    }
    
    public static int getCurrentPartenaireId() {
        return currentPartenaireId;
    }
    
    // Client
    public static void setCurrentClientId(int clientId) {
        currentClientId = clientId;
    }
    
    public static int getCurrentClientId() {
        return currentClientId;
    }
    
    // Clear session
    public static void clearSession() {
        currentUser = null;
        currentPartenaireId = 0;
        currentClientId = 0;
    }
}
