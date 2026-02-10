package com.pi.entities;

public class CommandeItem {
    private int id;
    private int commandeId;
    private String produitNom;
    private int quantite;
    private double prixUnitaire;
    private double sousTotal;

    // Constructeur
    public CommandeItem() {}

    // Getters
    public int getId() { return id; }
    public int getCommandeId() { return commandeId; }
    public String getProduitNom() { return produitNom; }
    public int getQuantite() { return quantite; }
    public double getPrixUnitaire() { return prixUnitaire; }
    public double getSousTotal() { return sousTotal; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setCommandeId(int commandeId) { this.commandeId = commandeId; }
    public void setProduitNom(String produitNom) { this.produitNom = produitNom; }
    public void setQuantite(int quantite) {
        this.quantite = quantite;
        // Recalculer le sous-total automatiquement
        this.sousTotal = this.quantite * this.prixUnitaire;
    }
    public void setPrixUnitaire(double prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
        // Recalculer le sous-total automatiquement
        this.sousTotal = this.quantite * this.prixUnitaire;
    }
    public void setSousTotal(double sousTotal) { this.sousTotal = sousTotal; }
}