package com.pi.entities;

import java.util.Date;

public class commande {
    private int id;
    private String clientNom;
    private String clientEmail;
    private Date dateCommande;
    private double total;
    private String statut;

    // Constructeurs
    public commande() {}

    public commande(String clientNom, String clientEmail, Date dateCommande, double total, String statut) {
        this.clientNom = clientNom;
        this.clientEmail = clientEmail;
        this.dateCommande = dateCommande;
        this.total = total;
        this.statut = statut;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getClientNom() { return clientNom; }
    public void setClientNom(String clientNom) { this.clientNom = clientNom; }

    public String getClientEmail() { return clientEmail; }
    public void setClientEmail(String clientEmail) { this.clientEmail = clientEmail; }

    public Date getDateCommande() { return dateCommande; }
    public void setDateCommande(Date dateCommande) { this.dateCommande = dateCommande; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    @Override
    public String toString() {
        return "Commande [id=" + id + ", client=" + clientNom + ", total=" + total + ", statut=" + statut + "]";
    }
}