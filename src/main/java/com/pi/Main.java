package com.pi;

import com.pi.entities.CommandeItem;
import com.pi.entities.Product;
import com.pi.entity.CommandeItemService;
import com.pi.entity.ProductService;
import com.pi.entities.commande;
import com.pi.entity.CommandeService;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== TEST SIMPLE : AJOUTER PRODUIT ===");

      /*  try {
            // 1. Créer le service produit
            //  ProductService productService = new ProductService();
            //  System.out.println("✅ Service produit initialisé\n");

            // 2. Créer et ajouter un produit SIMPLE
            //System.out.println("Création d'un produit...");

            // Product produit = new Product("Smartphone", 2000.00, 1);
            // produit.setDescription("Smartphone Android 128GB");
            //  produit.setQuantite(15);
            // produit.setCategorie("Électronique");
            // produit.setStatut("actif");

            // 3. Ajouter le produit
            // productService.ajouter(produit);

            // System.out.println("\n✅ PRODUIT AJOUTÉ AVEC SUCCÈS !");
            // System.out.println("==============================");
            // System.out.println("Nom: " + produit.getNom());
            //  System.out.println("Prix: " + produit.getPrix() + " DH");
            // System.out.println("Stock: " + produit.getQuantite());
            //  System.out.println("Catégorie: " + produit.getCategorie());
            // System.out.println("Partenaire ID: " + produit.getPartenaireId());

            // 4. Vérification rapide
            //  System.out.println("\n⚠️ Pour vérifier :");
            //  System.out.println("1. Ouvrez phpMyAdmin");
            // System.out.println("2. Allez dans votre base de données");
            // System.out.println("3. Cliquez sur la table 'products'");
            //  System.out.println("4. Votre produit devrait apparaître");

        } catch (Exception e) {

            e.printStackTrace();
        }

        // ====================================================================
        // NOUVELLE SECTION : TEST D'AJOUT DE COMMANDE
        // ====================================================================

        System.out.println("\n\n=== TEST SIMPLE : AJOUTER COMMANDE ===");

        try {
            // 1. Créer le service commande
            CommandeService commandeService = new CommandeService();
            System.out.println("✅ Service commande initialisé\n");

            // 2. Créer et ajouter une commande SIMPLE
            System.out.println("Création d'une commande...");

            commande commande = new commande();
            commande.setClientNom("Karim Ben Ahmed");
            commande.setDateCommande(new Date());
            commande.setTotal(899.99);
            commande.setStatut("EN_ATTENTE");

            // 3. Ajouter la commande
            commandeService.add(commande);

            System.out.println("\n✅ COMMANDE AJOUTÉE AVEC SUCCÈS !");
            System.out.println("================================");
            System.out.println("Client: " + commande.getClientNom());
            System.out.println("Date: " + commande.getDateCommande());
            System.out.println("Total: " + commande.getTotal() + " DH");
            System.out.println("Statut: " + commande.getStatut());

            // 4. Vérification rapide
            System.out.println("\n⚠️ Pour vérifier :");
            System.out.println("1. Ouvrez phpMyAdmin");
            System.out.println("2. Allez dans votre base de données");
            System.out.println("3. Cliquez sur la table 'commande'");
            System.out.println("4. Votre commande devrait apparaître");

        } catch (Exception e) {
            System.err.println("\n❌ ERREUR lors de l'ajout de la commande:");
            e.printStackTrace();
        }
    }
}

       */
        try {
            CommandeItemService service = new CommandeItemService();

            System.out.println("=== TEST CRUD COMPLET COMMANDE ITEM ===\n");

            // 1. AJOUTER
            System.out.println("1. AJOUTER un item...");
            CommandeItem item1 = new CommandeItem();
            item1.setCommandeId(1);
            item1.setProduitNom("iPhone 15");
            item1.setQuantite(1);
            item1.setPrixUnitaire(1299.99);
            service.add(item1);
            System.out.println("✅ Item ajouté: iPhone 15");

            // 2. LIRE (après ajout, on suppose l'item a l'ID 1)
            System.out.println("\n2. LIRE les items de la commande #1...");
            List<CommandeItem> items = service.getByCommandeId(1);
            System.out.println("✅ " + items.size() + " item(s) trouvé(s)");
        } catch (Exception e) {
            System.err.println("\n❌ ERREUR:");
            e.printStackTrace();
        }
    }
}