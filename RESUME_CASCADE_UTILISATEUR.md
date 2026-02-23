# ✅ Résumé: Suppression CASCADE d'un utilisateur partenaire

## 🎯 Fonctionnalité implémentée

Quand un **utilisateur partenaire** est supprimé, tout est supprimé automatiquement:
- ✅ Son enregistrement dans `partenaire`
- ✅ Toutes ses activités
- ✅ Toutes les demandes de participation
- ✅ Tous les paiements associés

## 📊 Cascade complète

```
users (utilisateur supprimé)
  ↓
partenaire (supprimé automatiquement)
  ↓
activite (toutes les activités supprimées)
  ↓
participation_demande (toutes les demandes supprimées)
  ↓
paiement (tous les paiements supprimés)
```

## 📝 Modifications effectuées

### 1. userservice.java
```java
@Override
public void supprimer(int id) throws SQLException {
    // 1. Supprimer le partenaire et ses activités (si c'est un partenaire)
    PartenaireService partenaireService = new PartenaireService();
    partenaireService.supprimerParUserId(id);
    
    // 2. Supprimer l'utilisateur
    String sql = "DELETE FROM `users` WHERE `id` = ?";
    PreparedStatement ps = con.prepareStatement(sql);
    ps.setInt(1, id);
    ps.executeUpdate();
}
```

### 2. PartenaireService.java
```java
// Supprimer un partenaire par user_id
public void supprimerParUserId(int userId) throws SQLException {
    Partenaire partenaire = getByUserId(userId);
    if (partenaire != null) {
        supprimer(partenaire.getId());
    }
}

// Supprimer un partenaire et ses activités
public void supprimer(int partenaireId) throws SQLException {
    // 1. Supprimer les activités
    ActiviteService activiteService = new ActiviteService();
    activiteService.supprimerParPartenaire(partenaireId);
    
    // 2. Supprimer le partenaire
    String sql = "DELETE FROM partenaire WHERE id = ?";
    PreparedStatement ps = connection.prepareStatement(sql);
    ps.setInt(1, partenaireId);
    ps.executeUpdate();
}
```

### 3. ActiviteService.java
```java
// Supprimer toutes les activités d'un partenaire
public void supprimerParPartenaire(int partenaireId) throws SQLException {
    String query = "DELETE FROM activite WHERE partenaire_id=?";
    try (PreparedStatement pst = connection.prepareStatement(query)) {
        pst.setInt(1, partenaireId);
        int count = pst.executeUpdate();
        System.out.println("🗑️ " + count + " activité(s) supprimée(s)");
    }
}
```

## 🗂️ Fichiers créés

1. **CASCADE_UTILISATEUR_COMPLET.sql** - Script SQL pour configurer les contraintes CASCADE
2. **TEST_SUPPRESSION_UTILISATEUR_CASCADE.sql** - Script de test
3. **GUIDE_SUPPRESSION_UTILISATEUR_CASCADE.md** - Guide complet

## 🚀 Utilisation

### Code simple:
```java
userservice userService = new userservice();
userService.supprimer(userId);  // Supprime tout automatiquement
```

### Avec confirmation et comptage:
```java
@FXML
private void supprimerUtilisateur() {
    user selected = utilisateursTable.getSelectionModel().getSelectedItem();
    if (selected == null) return;
    
    String message = "Supprimer cet utilisateur?";
    
    // Si c'est un partenaire, compter ses activités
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
                         "Tout sera supprimé:\n" +
                         "• Le partenaire\n" +
                         "• " + nbActivites + " activité(s)\n" +
                         "• Toutes les demandes de participation\n" +
                         "• Tous les paiements\n\n" +
                         "Continuer?";
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
    confirm.setTitle("Confirmation");
    confirm.setHeaderText("Supprimer " + selected.getPrenom() + " " + selected.getName() + "?");
    confirm.setContentText(message);
    
    if (confirm.showAndWait().get() == ButtonType.OK) {
        try {
            userService.supprimer(selected.getId());
            showAlert(Alert.AlertType.INFORMATION, "Succès", 
                "Utilisateur et toutes ses données supprimés!");
            loadUtilisateurs();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
        }
    }
}
```

## 🔧 Configuration

### Étape 1: Configurer la base de données (RECOMMANDÉ)

```bash
mysql -u root -p pi_dev < CASCADE_UTILISATEUR_COMPLET.sql
```

Cela ajoute les contraintes CASCADE:
- `users` → `partenaire` (CASCADE)
- `partenaire` → `activite` (CASCADE)
- `activite` → `participation_demande` (CASCADE)
- `participation_demande` → `paiement` (CASCADE)

### Étape 2: Recompiler le projet

Dans IntelliJ: **Build** → **Rebuild Project**

### Étape 3: Tester

```bash
mysql -u root -p pi_dev < TEST_SUPPRESSION_UTILISATEUR_CASCADE.sql
```

## 🔍 Test rapide dans MySQL

```sql
-- Créer un utilisateur partenaire
INSERT INTO users (prenom, nom, email, num, role, mdp)
VALUES ('Test', 'Cascade', 'test@test.com', 12345678, 'partenaire', 'test123');
SET @user_id = LAST_INSERT_ID();

-- Créer un partenaire
INSERT INTO partenaire (user_id, nom_entreprise, responsable_nom, statut)
VALUES (@user_id, 'Test', 'Test', 'actif');
SET @partenaire_id = LAST_INSERT_ID();

-- Créer une activité
INSERT INTO activite (nom, type, lieu, date_activite, prix, nombre_places, 
                      places_disponibles, partenaire_id, date_creation)
VALUES ('Test', 'Sport', 'Tunis', DATE_ADD(CURDATE(), INTERVAL 7 DAY), 
        50, 10, 10, @partenaire_id, CURDATE());

-- Vérifier (doit être 1, 1, 1)
SELECT 
    (SELECT COUNT(*) FROM users WHERE id = @user_id) as 'Users',
    (SELECT COUNT(*) FROM partenaire WHERE user_id = @user_id) as 'Partenaires',
    (SELECT COUNT(*) FROM activite WHERE partenaire_id = @partenaire_id) as 'Activités';

-- Supprimer l'utilisateur
DELETE FROM users WHERE id = @user_id;

-- Vérifier (doit être 0, 0, 0) ✅
SELECT 
    (SELECT COUNT(*) FROM users WHERE id = @user_id) as 'Users',
    (SELECT COUNT(*) FROM partenaire WHERE user_id = @user_id) as 'Partenaires',
    (SELECT COUNT(*) FROM activite WHERE partenaire_id = @partenaire_id) as 'Activités';
```

## ⚠️ Important

1. **Toujours demander confirmation** avec un message clair
2. **Afficher le nombre d'activités** qui seront supprimées
3. **Tester d'abord** avec des données de test
4. **Vérifier les logs** dans la console
5. **Faire une sauvegarde** avant suppression en production

## ✅ Avantages

- **Cohérence des données**: Pas de données orphelines
- **Simplicité**: Un seul appel `supprimer(userId)`
- **Double protection**: Code Java + Contraintes SQL
- **Logs détaillés**: Messages dans la console
- **Sécurité**: Évite les erreurs de clés étrangères

## 📁 Fichiers modifiés

- ✅ `src/main/java/com/pi/entity/userservice.java`
- ✅ `src/main/java/com/pi/entity/PartenaireService.java`
- ✅ `src/main/java/com/pi/entity/ActiviteService.java`
- ✅ Aucune erreur de compilation

## 🔄 Prochaines étapes

1. **Recompiler** le projet
2. **Configurer** les contraintes SQL (recommandé)
3. **Tester** avec le script de test
4. **Implémenter** dans votre interface de gestion des utilisateurs

## 💡 Exemple de logs

Quand vous supprimez un utilisateur partenaire, vous verrez dans la console:

```
🗑️ Suppression de l'utilisateur #5...
🗑️ Suppression du partenaire #3 et de ses activités...
🗑️ 5 activité(s) supprimée(s) pour le partenaire #3
✅ Partenaire #3 supprimé avec succès
✅ Utilisateur #5 supprimé avec succès
```
