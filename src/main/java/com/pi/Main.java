package com.pi;

import com.pi.entities.Avis;
import com.pi.entities.CommandeItem;
import com.pi.entities.Commentaire;
import com.pi.entities.user;
import com.pi.service.AvisService;
import com.pi.service.CommandeItemService;
import com.pi.service.CommentaireService;
import com.pi.service.userservice;
import com.pi.validation.ValidationException;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;


public class Main {
    private static final Logger LOG = Logger.getLogger(Main.class.getName());
    public static void main(String[] args) {

        // ============================================================
        // TEST 1 : CRUD COMMANDE ITEM
        // ============================================================
        System.out.println("=== TEST CRUD COMPLET COMMANDE ITEM ===\n");

        try {
            CommandeItemService service = new CommandeItemService();

            // 1. AJOUTER
            System.out.println("1) AJOUTER un item...");
            CommandeItem item1 = new CommandeItem();
            item1.setCommandeId(1);
            item1.setProduitNom("iPhone 15");
            item1.setQuantite(1);
            item1.setPrixUnitaire(1299.99);
            service.add(item1);
            System.out.println("✅ Item ajouté: iPhone 15");

            // 2. LIRE
            System.out.println("\n2) LIRE les items de la commande #1...");
            List<CommandeItem> items = service.getByCommandeId(1);
            System.out.println("✅ " + items.size() + " item(s) trouvé(s)");

        } catch (Exception e) {
            LOG.log(Level.SEVERE,"❌ ERREUR COMMANDE ITEM:", e);
        }

        // ============================================================
        // TEST 2 : INTEGRATION USERS -> AVIS -> COMMENTAIRES
        // ============================================================
        System.out.println("\n=== TEST INTEGRATION: USERS -> AVIS -> COMMENTAIRES ===\n");

        try {
            userservice userService = new userservice();
            AvisService avisService = new AvisService();
            CommentaireService commentaireService = new CommentaireService();

            // 1) Assure au moins 1 user
            List<user> users = userService.afficher();
            if (users.isEmpty()) {
                user newUser = new user("Ben Ali", "rayen@test.tn", "Rayen");
                userService.ajouter(newUser);
                users = userService.afficher();
            }

            user u = users.get(0);
            System.out.println("User utilisé: " + u);

            // 2) Ajouter un avis lié au user
            Avis avis = new Avis(u.getId(), 5, "Super voyage", "Expérience top, je recommande !");
            avisService.ajouter(avis);
            System.out.println("✅ Avis ajouté: " + avis);

            // 3) Ajouter commentaire lié à avis + user
            Commentaire com = new Commentaire(avis.getId(), u.getId(), "Merci pour le retour !");
            commentaireService.ajouter(com);
            System.out.println("✅ Commentaire ajouté: " + com);

            // 4) Lire commentaires de cet avis
            List<Commentaire> commentaires = commentaireService.afficherParAvis(avis.getId());
            System.out.println("✅ Commentaires pour avis #" + avis.getId() + ": " + commentaires.size());

        } catch (ValidationException ve) {
            System.err.println("❌ Validation: " + ve.getMessage());
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "❌ SQL Error", e);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "❌ Erreur inattendue", e);
        }
    }
}
