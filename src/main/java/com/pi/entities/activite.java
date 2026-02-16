package com.pi.entities;
import java.time.LocalDateTime;
public class activite {
    private int id;
    private String titre;
    private String type;
    private String genreCible; // MASCULIN / FEMININ / MIXTE
    private String lieu;
    private LocalDateTime dateActivite;
    private String description;
    private int createurId;

    public activite() {}

    public activite(String titre, String type, String genreCible, String lieu,
                    LocalDateTime dateActivite, String description, int createurId) {
        this.titre = titre;
        this.type = type;
        this.genreCible = genreCible;
        this.lieu = lieu;
        this.dateActivite = dateActivite;
        this.description = description;
        this.createurId = createurId;
    }

    // getters/setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getGenreCible() { return genreCible; }
    public void setGenreCible(String genreCible) { this.genreCible = genreCible; }

    public String getLieu() { return lieu; }
    public void setLieu(String lieu) { this.lieu = lieu; }

    public LocalDateTime getDateActivite() { return dateActivite; }
    public void setDateActivite(LocalDateTime dateActivite) { this.dateActivite = dateActivite; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getCreateurId() { return createurId; }
    public void setCreateurId(int createurId) { this.createurId = createurId; }

    @Override
    public String toString() {
        return "Activite{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", type='" + type + '\'' +
                ", genreCible='" + genreCible + '\'' +
                ", lieu='" + lieu + '\'' +
                ", dateActivite=" + dateActivite +
                ", createurId=" + createurId +
                '}';
    }

}
