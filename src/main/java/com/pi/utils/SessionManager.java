package com.pi.utils;

import com.pi.entities.user;

/**
 * Gestionnaire de session pour stocker l'utilisateur connecté
 */
public class SessionManager {
    
    private static SessionManager instance;
    private user currentUser;
    
    private SessionManager() {}
    
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    
    public void setCurrentUser(user user) {
        this.currentUser = user;
        System.out.println("✅ Session - Utilisateur connecté: " + user.getName() + " (ID: " + user.getId() + ", Role: " + user.getRole() + ")");
    }
    
    public user getCurrentUser() {
        return currentUser;
    }
    
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    public void logout() {
        System.out.println("🔓 Déconnexion de: " + (currentUser != null ? currentUser.getName() : "inconnu"));
        currentUser = null;
    }
}
