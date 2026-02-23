# ✅ Résumé: Suppression CASCADE des partenaires

## 🎯 Fonctionnalité implémentée

Quand un partenaire est supprimé, **toutes ses activités sont automatiquement supprimées**.

## 📝 Modifications effectuées

### 1. ActiviteService.java
```java
// Nouvelle méthode pour supprimer toutes les activités d'un partenaire
public void supprimerParPartenaire(int partenaireId) throws SQLException {
    String query = "DELETE FROM activite WHERE partenaire_id=?";
    try (PreparedStatement pst = connection.prepareStatement(query)) {
        pst.setInt(1, partenaireId);
        int count = pst.executeUpdate();
        System.out.println("🗑️ " + count + " activité(s) supprimée(s)");
    }
}
```

### 2. PartenaireService.java
```java
// Nouvelle méthode pour supprimer un partenaire et ses activités
public void supprimer(int partenaireId) throws SQLException {
    // 1. Supprimer d'abord les activités
    ActiviteService activiteService = new ActiviteService();
    activiteService.supprimerParPartenaire(partenaireId);
    
    // 2. Supprimer le partenaire
    String sql = "DELETE FROM partenaire WHERE id = ?";
    PreparedStatement ps = connection.prepareStatement(sql);
    ps.setInt(1, partenaireId);
    ps.executeUpdate();
}

// Méthode alternative par user_id
public void supprimerParUserId(int userId) throws SQLException {
    Partenaire partenaire = getByUserId(userId);
    if (partenaire != null) {
        supprimer(partenaire.getId());
    }
}
```

## 🗂️ Fichiers créés

1. **CASCADE_COMPLET_PARTENAIRE.sql** - Script SQL pour configurer les contraintes CASCADE dans la base de données
2. **AJOUTER_CASCADE_PARTENAIRE.sql** - Script SQL simple pour les activités uniquement
3. **TEST_SUPPRESSION_CASCADE.sql** - Script de test pour vérifier que ça fonctionne
4. **GUIDE_SUPPRESSION_CASCADE_PARTENAIRE.md** - Guide complet d'utilisation

## 🚀 Comment utiliser

### Dans votre code Java:

```java
PartenaireService partenaireService = new PartenaireService();

try {
    // Supprime le partenaire ET toutes ses activités
    partenaireService.supprimer(partenaireId);
    System.out.println("✅ Partenaire et activités supprimés");
} catch (SQLException e) {
    System.out.println("❌ Erreur: " + e.getMessage());
}
```

### Dans un contrôleur avec confirmation:

```java
@FXML
private void supprimerPartenaire() {
    Partenaire selected = partenairesTable.getSelectionModel().getSelectedItem();
    if (selected == null) return;
    
    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
    confirm.setTitle("Confirmation");
    confirm.setHeaderText("Supprimer le partenaire?");
    confirm.setContentText(
        "⚠️ Attention: Toutes les activités de ce partenaire seront supprimées!\n" +
        "Êtes-vous sûr?"
    );
    
    if (confirm.showAndWait().get() == ButtonType.OK) {
        try {
            partenaireService.supprimer(selected.getId());
            showAlert(Alert.AlertType.INFORMATION, "Succès", 
                "Partenaire et ses activités supprimés!");
            loadPartenaires();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
        }
    }
}
```

## 🔧 Configuration

### Étape 1: Configurer la base de données (OPTIONNEL mais recommandé)

Exécutez le script SQL pour ajouter les contraintes CASCADE:

```bash
mysql -u root -p pi_dev < CASCADE_COMPLET_PARTENAIRE.sql
```

Cela configure la cascade au niveau de la base de données:
- Partenaire supprimé → Activités supprimées
- Activité supprimée → Demandes de participation supprimées
- Demande supprimée → Paiements supprimés

### Étape 2: Recompiler le projet

Dans IntelliJ: **Build** → **Rebuild Project**

### Étape 3: Tester

Exécutez le script de test:
```bash
mysql -u root -p pi_dev < TEST_SUPPRESSION_CASCADE.sql
```

Ou testez dans votre application Java.

## 🔍 Vérification

### Test rapide dans MySQL:

```sql
-- Créer un partenaire
INSERT INTO partenaire (user_id, nom_entreprise, responsable_nom, statut)
VALUES (999, 'Test', 'Test', 'actif');

SET @id = LAST_INSERT_ID();

-- Créer une activité
INSERT INTO activite (nom, type, lieu, date_activite, prix, nombre_places, 
                      places_disponibles, partenaire_id, date_creation)
VALUES ('Test', 'Sport', 'Tunis', DATE_ADD(CURDATE(), INTERVAL 7 DAY), 
        50, 10, 10, @id, CURDATE());

-- Vérifier
SELECT COUNT(*) FROM activite WHERE partenaire_id = @id;  -- Résultat: 1

-- Supprimer le partenaire
DELETE FROM partenaire WHERE id = @id;

-- Vérifier que l'activité est supprimée
SELECT COUNT(*) FROM activite WHERE partenaire_id = @id;  -- Résultat: 0 ✅
```

## 📊 Cascade complète

```
Partenaire supprimé
  │
  └─> Activités supprimées (automatique)
        │
        └─> Demandes de participation supprimées (si CASCADE configuré)
              │
              └─> Paiements supprimés (si CASCADE configuré)
```

## ✅ Avantages

1. **Double protection**: Code Java + Contraintes SQL
2. **Cohérence des données**: Pas d'activités orphelines
3. **Simplicité**: Un seul appel `supprimer(partenaireId)`
4. **Logs**: Messages dans la console pour le débogage
5. **Sécurité**: Évite les erreurs de clés étrangères

## ⚠️ Important

- Toujours demander confirmation avant suppression
- Informer l'utilisateur que les activités seront supprimées
- Tester d'abord avec des données de test
- Vérifier les logs dans la console

## 🎓 Exemple complet avec comptage

```java
@FXML
private void supprimerPartenaire() {
    Partenaire selected = partenairesTable.getSelectionModel().getSelectedItem();
    if (selected == null) {
        showAlert(Alert.AlertType.WARNING, "Attention", "Sélectionnez un partenaire");
        return;
    }
    
    try {
        // Compter les activités avant suppression
        ActiviteService activiteService = new ActiviteService();
        List<Activite> activites = activiteService.getByPartenaire(selected.getId());
        int nbActivites = activites.size();
        
        // Confirmation avec nombre d'activités
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer " + selected.getNomEntreprise() + "?");
        confirm.setContentText(
            "Ce partenaire a " + nbActivites + " activité(s).\n" +
            "Toutes seront supprimées!\n\n" +
            "Continuer?"
        );
        
        if (confirm.showAndWait().get() == ButtonType.OK) {
            partenaireService.supprimer(selected.getId());
            showAlert(Alert.AlertType.INFORMATION, "Succès", 
                "Partenaire et " + nbActivites + " activité(s) supprimés!");
            loadPartenaires();
        }
        
    } catch (SQLException e) {
        showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
        e.printStackTrace();
    }
}
```

## 📁 Fichiers modifiés

- ✅ `src/main/java/com/pi/entity/ActiviteService.java`
- ✅ `src/main/java/com/pi/entity/PartenaireService.java`
- ✅ Aucune erreur de compilation

## 🔄 Prochaines étapes

1. **Recompiler** le projet dans IntelliJ
2. **Tester** avec un partenaire de test
3. **Configurer** les contraintes SQL (optionnel)
4. **Implémenter** dans votre interface de gestion des partenaires
