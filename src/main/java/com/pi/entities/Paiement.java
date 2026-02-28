package com.pi.entities;

import java.util.Date;

public class Paiement {
    private int id;
    private int commandeId;
    private String methodePaiement; // KONNECT, PAYPAL, CARTE_BANCAIRE, ESPECES
    private double montant;
    private String statut; // EN_ATTENTE, VALIDE, REFUSE, ANNULE
    private String transactionId;
    private String referenceExterne;
    private Date datePaiement;
    private String detailsJson; // Pour stocker les détails de la transaction

    public Paiement() {}

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCommandeId() { return commandeId; }
    public void setCommandeId(int commandeId) { this.commandeId = commandeId; }

    public String getMethodePaiement() { return methodePaiement; }
    public void setMethodePaiement(String methodePaiement) { this.methodePaiement = methodePaiement; }

    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getReferenceExterne() { return referenceExterne; }
    public void setReferenceExterne(String referenceExterne) { this.referenceExterne = referenceExterne; }

    public Date getDatePaiement() { return datePaiement; }
    public void setDatePaiement(Date datePaiement) { this.datePaiement = datePaiement; }

    public String getDetailsJson() { return detailsJson; }
    public void setDetailsJson(String detailsJson) { this.detailsJson = detailsJson; }

    @Override
    public String toString() {
        return "Paiement #" + id + " - " + methodePaiement + " - " + montant + " TND - " + statut;
    }
}
