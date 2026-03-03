package com.pi.entities;

import java.time.LocalDateTime;

public class Avis {
    private int id;
    private int userId;
    private int rating;
    private String titre;
    private String contenu;
    private LocalDateTime createdAt;

    public Avis() {}

    public Avis(int userId, int rating, String titre, String contenu) {
        this.userId = userId;
        this.rating = rating;
        this.titre = titre;
        this.contenu = contenu;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    // Méthode pour extraire le chemin de l'image du contenu
    public String getImagePath() {
        if (contenu != null && contenu.contains("[IMAGE:")) {
            try {
                int start = contenu.indexOf("[IMAGE:");
                int end = contenu.indexOf("]", start);
                if (start != -1 && end != -1) {
                    String imageTag = contenu.substring(start + 7, end);
                    String[] parts = imageTag.split(" - ");
                    if (parts.length == 2) {
                        return parts[1].trim();
                    }
                }
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }
    
    // Méthode pour extraire l'URL du GIF du contenu
    public String getGifUrl() {
        if (contenu != null && contenu.contains("[GIF:")) {
            try {
                int start = contenu.indexOf("[GIF:");
                int end = contenu.indexOf("]", start);
                if (start != -1 && end != -1) {
                    return contenu.substring(start + 5, end).trim();
                }
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }
    
    // Méthode pour savoir s'il y a une image ou un GIF
    public String getMediaPath() {
        String imagePath = getImagePath();
        if (imagePath != null) return imagePath;
        return getGifUrl();
    }

    @Override
    public String toString() {
        return "Avis{id=" + id + ", userId=" + userId + ", rating=" + rating + ", titre='" + titre + "'}";
    }
}