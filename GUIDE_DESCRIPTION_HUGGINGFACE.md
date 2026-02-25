# 📝 Guide: Description + HuggingFace + Interface Améliorée

## 🎯 Objectifs

1. Ajouter un champ `description` à la table `activite`
2. Intégrer HuggingFace pour la summarization automatique
3. Améliorer l'interface de gestion des activités avec:
   - Filtres (type, date, lieu)
   - Bouton "Ajouter" qui affiche/cache le formulaire
   - Liste des activités avec boutons Modifier/Supprimer

---

## Étape 1: Modifier la Base de Données

Exécutez ce script SQL dans phpMyAdmin:

```sql
-- Ajouter le champ description
ALTER TABLE activite 
ADD COLUMN description TEXT NULL AFTER nom;

-- Vérifier
DESCRIBE activite;
```

---

## Étape 2: Configuration HuggingFace

### 2.1 Obtenir une clé API HuggingFace

1. Allez sur https://huggingface.co/
2. Créez un compte (gratuit)
3. Allez dans Settings → Access Tokens
4. Créez un nouveau token (Read access suffit)
5. Copiez le token

### 2.2 Configurer le token

Modifiez `src/main/java/com/pi/utils/HuggingFaceService.java`:

```java
private static final String API_TOKEN = "hf_VOTRE_TOKEN_ICI";
```

---

## Étape 3: Ajouter la Dépendance JSON

Ajoutez dans `pom.xml`:

```xml
<dependency>
    <groupId>org.json</groupId>
    <artifactId>json</artifactId>
    <version>20230227</version>
</dependency>
```

---

## Étape 4: Utilisation

### Dans le contrôleur d'ajout d'activité:

```java
import com.pi.utils.HuggingFaceService;

// Lors de l'ajout d'une activité
String description = descriptionField.getText();

// Si la description est longue, la résumer
if (description.length() > 500) {
    String summary = HuggingFaceService.summarizeText(description);
    activite.setDescription(summary);
} else {
    activite.setDescription(description);
}

// Ou générer automatiquement si vide
if (description == null || description.trim().isEmpty()) {
    description = HuggingFaceService.generateActivityDescription(
        nom, type, lieu, date.toString()
    );
    activite.setDescription(description);
}
```

---

## Étape 5: Interface Améliorée

### Structure de l'interface:

```
┌─────────────────────────────────────────────┐
│  [Filtres: Type | Lieu | Date]  [Ajouter]  │
├─────────────────────────────────────────────┤
│                                             │
│  [Formulaire d'ajout] (caché par défaut)   │
│                                             │
├─────────────────────────────────────────────┤
│  Liste des activités:                       │
│  ┌───────────────────────────────────────┐ │
│  │ Activité 1  [Modifier] [Supprimer]   │ │
│  │ Activité 2  [Modifier] [Supprimer]   │ │
│  │ Activité 3  [Modifier] [Supprimer]   │ │
│  └───────────────────────────────────────┘ │
└─────────────────────────────────────────────┘
```

---

## Étape 6: Fonctionnalités

### Filtrage:
- Par type: ComboBox avec tous les types
- Par lieu: ComboBox avec les 24 gouvernorats
- Par date: DatePicker (activités à partir de cette date)

### Bouton Ajouter:
- Clic 1: Affiche le formulaire
- Clic 2: Cache le formulaire
- Texte change: "Ajouter" ↔ "Annuler"

### Liste des activités:
- TableView avec colonnes: Nom, Type, Lieu, Date, Places, Actions
- Bouton Modifier: Charge l'activité dans le formulaire
- Bouton Supprimer: Demande confirmation puis supprime

---

## Étape 7: Exemple de Code

### Controller:

```java
@FXML private VBox formulairePane;
@FXML private Button ajouterBtn;
@FXML private TableView<Activite> activitesTable;
@FXML private ComboBox<String> filtreTypeCombo;
@FXML private ComboBox<String> filtreLieuCombo;
@FXML private DatePicker filtreDatePicker;
@FXML private TextArea descriptionArea;

private boolean formulaireVisible = false;

@FXML
public void initialize() {
    formulairePane.setVisible(false);
    formulairePane.setManaged(false);
    setupFiltres();
    loadActivites();
}

@FXML
private void toggleFormulaire() {
    formulaireVisible = !formulaireVisible;
    formulairePane.setVisible(formulaireVisible);
    formulairePane.setManaged(formulaireVisible);
    
    if (formulaireVisible) {
        ajouterBtn.setText("Annuler");
        ajouterBtn.setStyle("-fx-background-color: #EF4444;");
    } else {
        ajouterBtn.setText("Ajouter");
        ajouterBtn.setStyle("");
        clearForm();
    }
}

@FXML
private void ajouterActivite() {
    String description = descriptionArea.getText();
    
    // Générer automatiquement si vide
    if (description == null || description.trim().isEmpty()) {
        description = HuggingFaceService.generateActivityDescription(
            nomField.getText(),
            typeCombo.getValue(),
            lieuCombo.getValue(),
            dateActivitePicker.getValue().toString()
        );
    }
    
    // Résumer si trop long
    if (description.length() > 500) {
        description = HuggingFaceService.summarizeText(description);
    }
    
    Activite activite = new Activite(
        nomField.getText(),
        description,
        typeCombo.getValue(),
        lieuCombo.getValue(),
        dateActivitePicker.getValue(),
        imagePath,
        Double.parseDouble(prixField.getText()),
        Integer.parseInt(placesField.getText()),
        partenaireId
    );
    
    activiteService.ajouter(activite);
    loadActivites();
    toggleFormulaire();
}

@FXML
private void appliquerFiltres() {
    String type = filtreTypeCombo.getValue();
    String lieu = filtreLieuCombo.getValue();
    LocalDate date = filtreDatePicker.getValue();
    
    List<Activite> filtered = activitesList.stream()
        .filter(a -> type == null || type.equals("Tous") || a.getType().equals(type))
        .filter(a -> lieu == null || lieu.equals("Tous") || a.getLieu().equals(lieu))
        .filter(a -> date == null || !a.getDateActivite().isBefore(date))
        .collect(Collectors.toList());
    
    activitesTable.setItems(FXCollections.observableArrayList(filtered));
}
```

---

## Étape 8: Mise à Jour du Service

Modifiez `ActiviteService.java` pour inclure la description:

```java
public void ajouter(Activite activite) throws SQLException {
    String query = "INSERT INTO activite (nom, description, type, lieu, date_activite, images, prix, nombre_places, places_disponibles, partenaire_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    PreparedStatement pst = connection.prepareStatement(query);
    pst.setString(1, activite.getNom());
    pst.setString(2, activite.getDescription());
    pst.setString(3, activite.getType());
    pst.setString(4, activite.getLieu());
    pst.setDate(5, java.sql.Date.valueOf(activite.getDateActivite()));
    pst.setString(6, activite.getImages());
    pst.setDouble(7, activite.getPrix());
    pst.setInt(8, activite.getNombrePlaces());
    pst.setInt(9, activite.getPlacesDisponibles());
    pst.setInt(10, activite.getPartenaireId());
    
    pst.executeUpdate();
}
```

---

## ✅ Checklist

- [ ] Champ `description` ajouté à la base de données
- [ ] Token HuggingFace configuré
- [ ] Dépendance JSON ajoutée au pom.xml
- [ ] Entité Activite mise à jour
- [ ] Service Activite mis à jour
- [ ] Interface avec filtres créée
- [ ] Bouton toggle formulaire fonctionnel
- [ ] Intégration HuggingFace testée

---

## 🚀 Prochaines Étapes

1. Exécuter `ADD_DESCRIPTION_FIELD.sql`
2. Configurer le token HuggingFace
3. Ajouter la dépendance JSON
4. Recompiler: `mvn clean compile`
5. Tester l'ajout d'activité avec description
6. Tester la summarization automatique

---

## 📝 Notes

- La summarization HuggingFace nécessite une connexion internet
- En cas d'échec de l'API, un résumé simple est généré automatiquement
- Le modèle `facebook/bart-large-cnn` est gratuit mais limité en requêtes
- Pour production, considérez un plan payant ou un modèle local
