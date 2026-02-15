/*package com.pi.entity;

import com.pi.entities.activite;
import com.pi.utils.mydatabase;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ActiviteService implements icrud<activite> {

    private final Connection con;

    // 👉 On garde temporairement l’objet qui contient les nouvelles valeurs
    private activite toUpdate;

    public ActiviteService() {
        con = mydatabase.getInstance().getConnection();
    }

    // ✅ Setter pour définir les nouvelles valeurs avant modifier(id)
    public void setToUpdate(activite a) {
        this.toUpdate = a;
    }

    @Override
    public void ajouter(activite a) throws SQLException {
        String sql = "INSERT INTO activite(titre,type,genre_cible,lieu,date_activite,description,createur_id) " +
                "VALUES (?,?,?,?,?,?,?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a.getTitre());
            ps.setString(2, a.getType());
            ps.setString(3, a.getGenreCible()); // MASCULIN/FEMININ/MIXTE
            ps.setString(4, a.getLieu());
            ps.setTimestamp(5, Timestamp.valueOf(a.getDateActivite()));
            ps.setString(6, a.getDescription());
            ps.setInt(7, a.getCreateurId());
            ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM activite WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void modifier(int id) throws SQLException {
        if (toUpdate == null) {
            throw new SQLException("Erreur: setToUpdate() doit être appelé avant modifier(id)");
        }

        String sql = "UPDATE activite SET titre=?, type=?, genre_cible=?, lieu=?, date_activite=?, description=? " +
                "WHERE id=?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, toUpdate.getTitre());
            ps.setString(2, toUpdate.getType());
            ps.setString(3, toUpdate.getGenreCible());
            ps.setString(4, toUpdate.getLieu());
            ps.setTimestamp(5, Timestamp.valueOf(toUpdate.getDateActivite()));
            ps.setString(6, toUpdate.getDescription());
            ps.setInt(7, id);
            ps.executeUpdate();
        } finally {
            toUpdate = null; // reset
        }
    }

    @Override
    public List<activite> afficher() throws SQLException {
        List<activite> list = new ArrayList<>();
        String sql = "SELECT * FROM activite ORDER BY id DESC";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                activite a = new activite();
                a.setId(rs.getInt("id"));
                a.setTitre(rs.getString("titre"));
                a.setType(rs.getString("type"));
                a.setGenreCible(rs.getString("genre_cible"));
                a.setLieu(rs.getString("lieu"));

                Timestamp ts = rs.getTimestamp("date_activite");
                a.setDateActivite(ts != null ? ts.toLocalDateTime() : LocalDateTime.now());

                a.setDescription(rs.getString("description"));
                a.setCreateurId(rs.getInt("createur_id"));
                list.add(a);
            }
        }
        return list;
    }
}*/
