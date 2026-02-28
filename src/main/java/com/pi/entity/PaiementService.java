package com.pi.entity;

import com.pi.entities.Paiement;
import com.pi.utils.mydatabase;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

public class PaiementService {
    private Connection con;

    public PaiementService() {
        con = mydatabase.getInstance().getConnection();
    }

    // Créer un paiement
    public int creerPaiement(Paiement paiement) throws SQLException {
        String sql = "INSERT INTO paiement (commande_id, methode_paiement, montant, statut, " +
                    "transaction_id, reference_externe, date_paiement, details_json) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        PreparedStatement st = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        st.setInt(1, paiement.getCommandeId());
        st.setString(2, paiement.getMethodePaiement());
        st.setDouble(3, paiement.getMontant());
        st.setString(4, paiement.getStatut());
        st.setString(5, paiement.getTransactionId());
        st.setString(6, paiement.getReferenceExterne());
        st.setTimestamp(7, paiement.getDatePaiement() != null ? 
            new Timestamp(paiement.getDatePaiement().getTime()) : null);
        st.setString(8, paiement.getDetailsJson());
        
        st.executeUpdate();
        
        ResultSet rs = st.getGeneratedKeys();
        if (rs.next()) {
            int id = rs.getInt(1);
            paiement.setId(id);
            System.out.println("✅ Paiement créé avec ID: " + id);
            return id;
        }
        return -1;
    }

    // Mettre à jour le statut du paiement
    public void updateStatut(int paiementId, String statut, String transactionId) throws SQLException {
        String sql = "UPDATE paiement SET statut = ?, transaction_id = ?, date_paiement = NOW() WHERE id = ?";
        PreparedStatement st = con.prepareStatement(sql);
        st.setString(1, statut);
        st.setString(2, transactionId);
        st.setInt(3, paiementId);
        st.executeUpdate();
        System.out.println("✅ Statut paiement mis à jour: " + statut);
    }

    // Récupérer un paiement par ID
    public Paiement getById(int id) throws SQLException {
        String sql = "SELECT * FROM paiement WHERE id = ?";
        PreparedStatement st = con.prepareStatement(sql);
        st.setInt(1, id);
        ResultSet rs = st.executeQuery();
        
        if (rs.next()) {
            return mapResultSet(rs);
        }
        return null;
    }

    // Récupérer les paiements d'une commande
    public List<Paiement> getByCommande(int commandeId) throws SQLException {
        List<Paiement> paiements = new ArrayList<>();
        String sql = "SELECT * FROM paiement WHERE commande_id = ? ORDER BY date_paiement DESC";
        PreparedStatement st = con.prepareStatement(sql);
        st.setInt(1, commandeId);
        ResultSet rs = st.executeQuery();
        
        while (rs.next()) {
            paiements.add(mapResultSet(rs));
        }
        return paiements;
    }

    // Mapper ResultSet vers Paiement
    private Paiement mapResultSet(ResultSet rs) throws SQLException {
        Paiement p = new Paiement();
        p.setId(rs.getInt("id"));
        p.setCommandeId(rs.getInt("commande_id"));
        p.setMethodePaiement(rs.getString("methode_paiement"));
        p.setMontant(rs.getDouble("montant"));
        p.setStatut(rs.getString("statut"));
        p.setTransactionId(rs.getString("transaction_id"));
        p.setReferenceExterne(rs.getString("reference_externe"));
        Timestamp ts = rs.getTimestamp("date_paiement");
        if (ts != null) {
            p.setDatePaiement(new Date(ts.getTime()));
        }
        p.setDetailsJson(rs.getString("details_json"));
        return p;
    }
}
