package com.pi.entity;

import com.pi.entities.Activite;
import com.pi.utils.mydatabase;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ActiviteService implements icrud<Activite> {
    private Connection connection;

    public ActiviteService() {
        connection = mydatabase.getInstance().getConnection();
    }

    @Override
    public void ajouter(Activite activite) throws SQLException {
        String query = "INSERT INTO activite (nom, type, lieu, date_activite, images, prix, nombre_places, places_disponibles, partenaire_id, date_creation) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, activite.getNom());
            pst.setString(2, activite.getType());
            pst.setString(3, activite.getLieu());
            pst.setDate(4, Date.valueOf(activite.getDateActivite()));
            pst.setString(5, activite.getImages());
            pst.setDouble(6, activite.getPrix());
            pst.setInt(7, activite.getNombrePlaces());
            pst.setInt(8, activite.getNombrePlaces());
            pst.setInt(9, activite.getPartenaireId());
            pst.setDate(10, Date.valueOf(LocalDate.now()));
            pst.executeUpdate();
        }
    }

    @Override
    public void modifier(Activite activite) throws SQLException {
        String query = "UPDATE activite SET nom=?, type=?, lieu=?, date_activite=?, images=?, prix=?, nombre_places=? WHERE id=?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, activite.getNom());
            pst.setString(2, activite.getType());
            pst.setString(3, activite.getLieu());
            pst.setDate(4, Date.valueOf(activite.getDateActivite()));
            pst.setString(5, activite.getImages());
            pst.setDouble(6, activite.getPrix());
            pst.setInt(7, activite.getNombrePlaces());
            pst.setInt(8, activite.getId());
            pst.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {
        String query = "DELETE FROM activite WHERE id=?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);
            pst.executeUpdate();
        }
    }

    @Override
    public List<Activite> afficher() throws SQLException {
        List<Activite> activites = new ArrayList<>();
        // Requête simple sans JOIN pour éviter les erreurs si la table partenaire n'existe pas
        String query = "SELECT * FROM activite WHERE date_activite >= CURDATE() ORDER BY date_activite";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            while (rs.next()) {
                activites.add(mapResultSetToActivite(rs));
            }
        }
        return activites;
    }

    public List<Activite> getByPartenaire(int partenaireId) throws SQLException {
        List<Activite> activites = new ArrayList<>();
        // Requête avec JOIN pour récupérer le nom du partenaire
        String query = "SELECT a.*, " +
                      "COALESCE(p.nom, p.nom_entreprise, 'Partenaire #' + CAST(a.partenaire_id AS CHAR)) as partenaire_nom, " +
                      "COALESCE(p.email, '') as partenaire_email, " +
                      "COALESCE(p.telephone, '') as partenaire_telephone " +
                      "FROM activite a " +
                      "LEFT JOIN partenaire p ON a.partenaire_id = p.id " +
                      "WHERE a.partenaire_id=? " +
                      "ORDER BY a.date_activite DESC";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, partenaireId);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    activites.add(mapResultSetToActivite(rs));
                }
            }
        } catch (SQLException e) {
            // Si le JOIN échoue, utiliser la requête simple
            System.out.println("⚠️ JOIN échoué, utilisation requête simple pour partenaire " + partenaireId);
            e.printStackTrace();
            String simpleQuery = "SELECT * FROM activite WHERE partenaire_id=? ORDER BY date_activite DESC";
            try (PreparedStatement pst = connection.prepareStatement(simpleQuery)) {
                pst.setInt(1, partenaireId);
                try (ResultSet rs = pst.executeQuery()) {
                    while (rs.next()) {
                        Activite act = mapResultSetToActivite(rs);
                        act.setPartenaireNom("Partenaire #" + partenaireId);
                        activites.add(act);
                    }
                }
            }
        }
        return activites;
    }

    public Activite getById(int id) throws SQLException {
        String query = "SELECT * FROM activite WHERE id=?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToActivite(rs);
                }
            }
        }
        return null;
    }

    public void updatePlacesDisponibles(int activiteId, int nouvellePlaces) throws SQLException {
        String query = "UPDATE activite SET places_disponibles=? WHERE id=?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, nouvellePlaces);
            pst.setInt(2, activiteId);
            pst.executeUpdate();
        }
    }

    // Supprimer toutes les activités d'un partenaire (pour suppression en cascade)
    public void supprimerParPartenaire(int partenaireId) throws SQLException {
        String query = "DELETE FROM activite WHERE partenaire_id=?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, partenaireId);
            int count = pst.executeUpdate();
            System.out.println("🗑️ " + count + " activité(s) supprimée(s) pour le partenaire #" + partenaireId);
        }
    }

    // Méthode pour récupérer les activités avec les informations du partenaire (pour les clients)
    public List<Activite> getAllWithPartenaireInfo() throws SQLException {
        List<Activite> activites = new ArrayList<>();
        String query = "SELECT a.*, " +
                      "COALESCE(p.nom_entreprise, 'Non disponible') as partenaire_nom, " +
                      "COALESCE(p.responsable_telephone, 'Non disponible') as partenaire_telephone " +
                      "FROM activite a " +
                      "LEFT JOIN partenaire p ON a.partenaire_id = p.id " +
                      "WHERE a.date_activite >= CURDATE() " +
                      "ORDER BY a.date_activite";
        
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            while (rs.next()) {
                activites.add(mapResultSetToActivite(rs));
            }
        } catch (SQLException e) {
            // Si le JOIN échoue (table partenaire n'existe pas), utiliser la requête simple
            System.out.println("⚠️ Impossible de récupérer les infos partenaire, utilisation de la requête simple");
            e.printStackTrace();
            return afficher();
        }
        return activites;
    }

    private Activite mapResultSetToActivite(ResultSet rs) throws SQLException {
        Activite activite = new Activite();
        activite.setId(rs.getInt("id"));
        activite.setNom(rs.getString("nom"));
        activite.setType(rs.getString("type"));
        activite.setLieu(rs.getString("lieu"));
        activite.setDateActivite(rs.getDate("date_activite").toLocalDate());
        activite.setImages(rs.getString("images"));
        activite.setPrix(rs.getDouble("prix"));
        activite.setNombrePlaces(rs.getInt("nombre_places"));
        activite.setPlacesDisponibles(rs.getInt("places_disponibles"));
        activite.setPartenaireId(rs.getInt("partenaire_id"));
        activite.setDateCreation(rs.getDate("date_creation").toLocalDate());
        
        // Récupérer les informations du partenaire si disponibles
        try {
            activite.setPartenaireNom(rs.getString("partenaire_nom"));
            activite.setPartenaireEmail(rs.getString("partenaire_email"));
            activite.setPartenaireTelephone(rs.getString("partenaire_telephone"));
        } catch (SQLException e) {
            // Les colonnes du partenaire ne sont pas disponibles (requête sans JOIN)
        }
        
        return activite;
    }
}
