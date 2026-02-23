# 🗑️ Guide: Suppression en CASCADE des partenaires

## 🎯 Objectif
Quand un partenaire est supprimé, toutes ses données associées doivent être supprimées automatiquement:
- ✅ Ses activités
- ✅ Les demandes de participation à ses activités
- ✅ Les paiements liés à ces demandes

## 📋 Implémentation

### 1. Code Java (PartenaireService.java)

```java
// Supprimer un partenaire et toutes ses activités
public void supprimer(int partenaireId) throws SQLException {
    // 1. Supprimer d'abord toutes les activités
    ActiviteService activiteService = new ActiviteService();
    activiteService.supprimerParPartenaire(partenaireId);
    
    // 2. Supprimer le partenaire
    String sql = "DELETE FROM partenaire WHERE id = ?";
    PreparedStatement ps = connection.prepareStatement(sql);
    ps.setInt(1, partenaireId);
    ps.executeUpdate();
}
```

### 2. Code Java (ActiviteService.java)

```java
// Supprimer toutes les activités d'un partenaire
public void supprimerParPartenaire(int partenaireId) throws SQLException {
    String query = "DELETE FROM activite WHERE partenaire_id=?";
    try (PreparedStatement pst = connection.prepareStatement(query)) {
        pst.setInt(1, partenaireId);
        pst.executeUpdate();
    }
}
```

### 3. Base de données (Contraintes CASCADE)

Exécutez le script `CASCADE_COMPLET_PARTENAIRE.sql` pour configurer les contraintes:

```sql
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
// Exemple: Supprimer un partenaire
PartenaireService partenaireService = new PartenaireService();

try {
    // Supprime le partenaire ET toutes ses activités
    partenaireService.supprimer(partenaireId);
    
    System.out.println("✅ Partenaire et ses activités supprimés");
} catch (SQLException e) {
    System.out.println("❌ Erreur: " + e.getMessage());
}
```

### Dans un contrôleur:

```java
@FXML
private void supprimerPartenaire() {
    Partenaire selected = partenairesTable.getSelectionModel().getSelectedItem();
    if (selected == null) {
        showAlert(Alert.AlertType.WARNING, "Attention", "Sélectionnez un partenaire");
        return;
    }
    
    // Confirmation
    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
    confirm.setTitle("Confirmation");
    confirm.setHeaderText("Supprimer le partenaire?");
    confirm.setContentText(
        "Attention: Toutes les activités de ce partenaire seront également supprimées!\n" +
        "Êtes-vous sûr de vouloir continuer?"
    );
    
    if (confirm.showAndWait().get() == ButtonType.OK) {
        try {
            partenaireService.supprimer(selected.getId());
            showAlert(Alert.AlertType.INFORMATION, "Succès", 
                "Partenaire et ses activités supprimés avec succès!");
            loadPartenaires();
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
-- 1. Créer un partenaire de test
INSERT INTO partenaire (user_id, nom_entreprise, responsable_nom, statut)
VALUES (999, 'Test Suppression', 'Test', 'actif');

SET @test_id = LAST_INSERT_ID();

-- 2. Créer une activité pour ce partenaire
INSERT INTO activite (nom, type, lieu, date_activite, prix, nombre_places, 
                      places_disponibles, partenaire_id, date_creation)
VALUES ('Activité Test', 'Test', 'Tunis', DATE_ADD(CURDATE(), INTERVAL 7 DAY), 
        50.00, 10, 10, @test_id, CURDATE());

-- 3. Vérifier que l'activité existe
SELECT COUNT(*) FROM activite WHERE partenaire_id = @test_id;
-- Résultat: 1

-- 4. Supprimer le partenaire
DELETE FROM partenaire WHERE id = @test_id;

-- 5. Vérifier que l'activité a été supprimée automatiquement
SELECT COUNT(*) FROM activite WHERE partenaire_id = @test_id;
-- Résultat: 0 ✅
```

## 📊 Cascade complète

```
Partenaire supprimé
  │
  └─> Activités supprimées (CASCADE)
        │
        └─> Demandes de participation supprimées (CASCADE)
              │
              └─> Paiements supprimés (CASCADE)
```

## ⚠️ Important

1. **Double protection**: Le code Java ET les contraintes SQL assurent la suppression
2. **Confirmation utilisateur**: Toujours demander confirmation avant suppression
3. **Message clair**: Informer l'utilisateur que les activités seront aussi supprimées
4. **Logs**: Les méthodes affichent des messages dans la console pour le débogage

## 🔧 Configuration requise

### Étape 1: Exécuter le script SQL
```bash
mysql -u root -p pi_dev < CASCADE_COMPLET_PARTENAIRE.sql
```

### Étape 2: Recompiler le projet
Dans IntelliJ: **Build** → **Rebuild Project**

### Étape 3: Tester
1. Créer un partenaire de test
2. Créer une activité pour ce partenaire
3. Supprimer le partenaire
4. Vérifier que l'activité a été supprimée

## ✅ Fichiers modifiés

- `src/main/java/com/pi/entity/PartenaireService.java` - Méthode `supprimer()`
- `src/main/java/com/pi/entity/ActiviteService.java` - Méthode `supprimerParPartenaire()`
- `CASCADE_COMPLET_PARTENAIRE.sql` - Script de configuration
- `AJOUTER_CASCADE_PARTENAIRE.sql` - Script simple (activités seulement)

## 🎓 Exemple complet

```java
// Dans un contrôleur de gestion des partenaires
public class GestionPartenairesController {
    
    private PartenaireService partenaireService = new PartenaireService();
    
    @FXML
    private void supprimerPartenaire() {
        Partenaire selected = partenairesTable.getSelectionModel().getSelectedItem();
        
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", 
                "Veuillez sélectionner un partenaire");
            return;
        }
        
        // Compter les activités du partenaire
        try {
            ActiviteService activiteService = new ActiviteService();
            List<Activite> activites = activiteService.getByPartenaire(selected.getId());
            int nbActivites = activites.size();
            
            // Message de confirmation avec nombre d'activités
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirmation de suppression");
            confirm.setHeaderText("Supprimer " + selected.getNomEntreprise() + "?");
            confirm.setContentText(
                "Ce partenaire a " + nbActivites + " activité(s).\n" +
                "Toutes ces activités seront également supprimées!\n\n" +
                "Êtes-vous sûr de vouloir continuer?"
            );
            
            if (confirm.showAndWait().get() == ButtonType.OK) {
                partenaireService.supprimer(selected.getId());
                showAlert(Alert.AlertType.INFORMATION, "Succès", 
                    "Partenaire et " + nbActivites + " activité(s) supprimés!");
                loadPartenaires();
            }
            
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", 
                "Erreur lors de la suppression: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
```
