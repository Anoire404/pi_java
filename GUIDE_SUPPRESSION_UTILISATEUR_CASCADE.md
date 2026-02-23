# 🗑️ Guide: Suppression CASCADE d'un utilisateur partenaire

## 🎯 Objectif

Quand un **utilisateur partenaire** est supprimé, tout doit être supprimé automatiquement:
1. ✅ Son enregistrement dans la table `partenaire`
2. ✅ Toutes ses activités
3. ✅ Toutes les demandes de participation à ses activités
4. ✅ Tous les paiements liés

## 📊 Cascade complète

```
Utilisateur supprimé (table: users)
  │
  └─> Partenaire supprimé (table: partenaire)
        │
        └─> Activités supprimées (table: activite)
              │
              └─> Demandes de participation supprimées (table: participation_demande)
                    │
                    └─> Paiements supprimés (table: paiement)
```

## 📋 Implémentation

### 1. Code Java (userservice.java)

La méthode `supprimer()` a été modifiée pour supprimer d'abord le partenaire:

```java
@Override
public void supprimer(int id) throws SQLException {
    System.out.println("🗑️ Suppression de l'utilisateur #" + id + "...");
    
    // 1. Supprimer le partenaire et ses activités (si c'est un partenaire)
    PartenaireService partenaireService = new PartenaireService();
    try {
        partenaireService.supprimerParUserId(id);
    } catch (SQLException e) {
        System.out.println("⚠️ Aucun partenaire associé");
    }
    
    // 2. Supprimer l'utilisateur
    String sql = "DELETE FROM `users` WHERE `id` = ?";
    PreparedStatement ps = con.prepareStatement(sql);
    ps.setInt(1, id);
    ps.executeUpdate();
    
    System.out.println("✅ Utilisateur supprimé avec succès");
}
```

### 2. Code Java (PartenaireService.java)

Méthode pour supprimer un partenaire par user_id:

```java
public void supprimerParUserId(int userId) throws SQLException {
    Partenaire partenaire = getByUserId(userId);
    if (partenaire != null) {
        supprimer(partenaire.getId());  // Supprime le partenaire et ses activités
    }
}
```

### 3. Code Java (ActiviteService.java)

Méthode pour supprimer toutes les activités d'un partenaire:

```java
public void supprimerParPartenaire(int partenaireId) throws SQLException {
    String query = "DELETE FROM activite WHERE partenaire_id=?";
    try (PreparedStatement pst = connection.prepareStatement(query)) {
        pst.setInt(1, partenaireId);
        int count = pst.executeUpdate();
        System.out.println("🗑️ " + count + " activité(s) supprimée(s)");
    }
}
```

### 4. Base de données (Contraintes CASCADE)

Exécutez le script `CASCADE_UTILISATEUR_COMPLET.sql` pour configurer:

```sql
-- Partenaire supprimé quand utilisateur supprimé
ALTER TABLE partenaire
ADD CONSTRAINT fk_partenaire_user_cascade
FOREIGN KEY (user_id) REFERENCES users(id)
ON DELETE CASCADE;

-- Activités supprimées quand partenaire supprimé
ALTER TABLE activite
ADD CONSTRAINT fk_activite_partenaire_cascade
FOREIGN KEY (partenaire_id) REFERENCES partenaire(id)
ON DELETE CASCADE;

-- Demandes supprimées quand activité supprimée
ALTER TABLE participation_demande
ADD CONSTRAINT fk_participation_activite_cascade
FOREIGN KEY (activite_id) REFERENCES activite(id)
ON DELETE CASCADE;

-- Paiements supprimés quand demande supprimée
ALTER TABLE paiement
ADD CONSTRAINT fk_paiement_demande_cascade
FOREIGN KEY (demande_id) REFERENCES participation_demande(id)
ON DELETE CASCADE;
```

## 🚀 Utilisation

### Dans votre code Java:

```java
userservice userService = new userservice();

try {
    // Supprime l'utilisateur, son partenaire ET toutes ses activités
    userService.supprimer(userId);
    
    System.out.println("✅ Utilisateur et toutes ses données supprimés");
} catch (SQLException e) {
    System.out.println("❌ Erreur: " + e.getMessage());
}
```

### Dans un contrôleur avec confirmation:

```java
@FXML
private void supprimerUtilisateur() {
    user selected = utilisateursTable.getSelectionModel().getSelectedItem();
    if (selected == null) {
        showAlert(Alert.AlertType.WARNING, "Attention", "Sélectionnez un utilisateur");
        return;
    }
    
    // Vérifier si c'est un partenaire
    String message = "Êtes-vous sûr de vouloir supprimer cet utilisateur?";
    if ("partenaire".equals(selected.getRole())) {
        try {
            PartenaireService partenaireService = new PartenaireService();
            Partenaire partenaire = partenaireService.getByUserId(selected.getId());
            
            if (partenaire != null) {
                ActiviteService activiteService = new ActiviteService();
                List<Activite> activites = activiteService.getByPartenaire(partenaire.getId());
                int nbActivites = activites.size();
                
                message = "⚠️ ATTENTION!\n\n" +
                         "Cet utilisateur est un partenaire avec " + nbActivites + " activité(s).\n\n" +
                         "La suppression entraînera:\n" +
                         "• Suppression du partenaire\n" +
                         "• Suppression de " + nbActivites + " activité(s)\n" +
                         "• Suppression de toutes les demandes de participation\n" +
                         "• Suppression de tous les paiements associés\n\n" +
                         "Êtes-vous VRAIMENT sûr?";
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // Confirmation
    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
    confirm.setTitle("Confirmation de suppression");
    confirm.setHeaderText("Supprimer " + selected.getPrenom() + " " + selected.getName() + "?");
    confirm.setContentText(message);
    
    if (confirm.showAndWait().get() == ButtonType.OK) {
        try {
            userService.supprimer(selected.getId());
            showAlert(Alert.AlertType.INFORMATION, "Succès", 
                "Utilisateur et toutes ses données supprimés avec succès!");
            loadUtilisateurs();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", 
                "Erreur lors de la suppression: " + e.getMessage());
        }
    }
}
```

## 🔍 Vérification

### Test manuel dans MySQL:

```sql
-- 1. Créer un utilisateur partenaire
INSERT INTO users (prenom, nom, email, num, role, mdp)
VALUES ('Test', 'Cascade', 'test@test.com', 12345678, 'partenaire', 'test123');

SET @user_id = LAST_INSERT_ID();

-- 2. Créer un partenaire pour cet utilisateur
INSERT INTO partenaire (user_id, nom_entreprise, responsable_nom, statut)
VALUES (@user_id, 'Test Entreprise', 'Test', 'actif');

SET @partenaire_id = LAST_INSERT_ID();

-- 3. Créer une activité
INSERT INTO activite (nom, type, lieu, date_activite, prix, nombre_places, 
                      places_disponibles, partenaire_id, date_creation)
VALUES ('Test', 'Sport', 'Tunis', DATE_ADD(CURDATE(), INTERVAL 7 DAY), 
        50, 10, 10, @partenaire_id, CURDATE());

-- 4. Vérifier que tout existe
SELECT COUNT(*) FROM users WHERE id = @user_id;           -- 1
SELECT COUNT(*) FROM partenaire WHERE user_id = @user_id; -- 1
SELECT COUNT(*) FROM activite WHERE partenaire_id = @partenaire_id; -- 1

-- 5. Supprimer l'utilisateur
DELETE FROM users WHERE id = @user_id;

-- 6. Vérifier que tout a été supprimé
SELECT COUNT(*) FROM users WHERE id = @user_id;           -- 0 ✅
SELECT COUNT(*) FROM partenaire WHERE user_id = @user_id; -- 0 ✅
SELECT COUNT(*) FROM activite WHERE partenaire_id = @partenaire_id; -- 0 ✅
```

## 🔧 Configuration requise

### Étape 1: Exécuter le script SQL

```bash
mysql -u root -p pi_dev < CASCADE_UTILISATEUR_COMPLET.sql
```

Ou dans MySQL Workbench:
1. Ouvrir `CASCADE_UTILISATEUR_COMPLET.sql`
2. Exécuter le script
3. Vérifier que toutes les contraintes sont ajoutées

### Étape 2: Recompiler le projet

Dans IntelliJ: **Build** → **Rebuild Project**

### Étape 3: Tester

Exécutez le script de test:
```bash
mysql -u root -p pi_dev < TEST_SUPPRESSION_UTILISATEUR_CASCADE.sql
```

## ⚠️ Important

1. **Confirmation obligatoire**: Toujours demander confirmation avant suppression
2. **Message clair**: Informer l'utilisateur de TOUT ce qui sera supprimé
3. **Afficher les nombres**: Montrer combien d'activités seront supprimées
4. **Logs détaillés**: Les méthodes affichent des messages dans la console
5. **Test d'abord**: Tester avec des données de test avant production

## 📊 Exemple de message de confirmation

```
⚠️ ATTENTION!

Cet utilisateur est un partenaire avec 5 activité(s).

La suppression entraînera:
• Suppression du partenaire
• Suppression de 5 activité(s)
• Suppression de toutes les demandes de participation
• Suppression de tous les paiements associés

Êtes-vous VRAIMENT sûr?
```

## ✅ Fichiers modifiés

- `src/main/java/com/pi/entity/userservice.java` - Méthode `supprimer()` modifiée
- `src/main/java/com/pi/entity/PartenaireService.java` - Méthode `supprimerParUserId()`
- `src/main/java/com/pi/entity/ActiviteService.java` - Méthode `supprimerParPartenaire()`

## 📁 Scripts SQL créés

- `CASCADE_UTILISATEUR_COMPLET.sql` - Configuration complète des contraintes
- `TEST_SUPPRESSION_UTILISATEUR_CASCADE.sql` - Script de test

## 🎓 Scénarios d'utilisation

### Scénario 1: Utilisateur simple (non partenaire)
```java
userService.supprimer(userId);
// Supprime uniquement l'utilisateur
```

### Scénario 2: Utilisateur partenaire sans activités
```java
userService.supprimer(userId);
// Supprime l'utilisateur et le partenaire
```

### Scénario 3: Utilisateur partenaire avec activités
```java
userService.supprimer(userId);
// Supprime:
// - L'utilisateur
// - Le partenaire
// - Toutes les activités
// - Toutes les demandes de participation
// - Tous les paiements
```

## 🔒 Sécurité

- La suppression est irréversible
- Toujours faire une sauvegarde avant suppression en production
- Vérifier les logs pour confirmer ce qui a été supprimé
- Tester d'abord avec des données de test

## 💡 Conseils

1. Ajouter un système de "soft delete" (marquer comme supprimé au lieu de supprimer)
2. Créer une table d'historique pour garder une trace
3. Envoyer un email de confirmation après suppression
4. Logger toutes les suppressions dans un fichier
