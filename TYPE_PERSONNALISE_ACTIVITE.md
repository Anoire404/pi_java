# Type Personnalisé pour les Activités

## Fonctionnalité

Permet au partenaire de sélectionner "Autre" dans le type d'activité et de saisir un type personnalisé.

## Fonctionnement

### 1. Liste des Types Prédéfinis

```
- Sport
- Culture
- Aventure
- Gastronomie
- Détente
- Éducatif
- Autre  ← Nouvelle option
```

### 2. Sélection de "Autre"

Quand le partenaire sélectionne "Autre":
- Un TextField apparaît automatiquement sous le ComboBox
- Le TextField a le focus pour saisie immédiate
- Placeholder: "Entrez le type personnalisé..."

### 3. Saisie du Type Personnalisé

Le partenaire peut entrer n'importe quel type:
- Exemples: "Randonnée", "Yoga", "Photographie", "Cuisine", etc.
- Validation: Le champ ne peut pas être vide

### 4. Enregistrement

Le type personnalisé est enregistré dans la base de données:
- Si "Sport" sélectionné → Enregistre "Sport"
- Si "Autre" + "Randonnée" → Enregistre "Randonnée"

## Interface Utilisateur

### Vue Normale (Type Prédéfini)

```
┌─────────────────────────────────────┐
│ Type:                               │
├─────────────────────────────────────┤
│ [Gastronomie          ▼]            │
└─────────────────────────────────────┘
```

### Vue avec "Autre" Sélectionné

```
┌─────────────────────────────────────┐
│ Type:                               │
├─────────────────────────────────────┤
│ [Autre                ▼]            │
├─────────────────────────────────────┤
│ [Entrez le type personnalisé...]    │ ← TextField apparaît
└─────────────────────────────────────┘
```

### Exemple de Saisie

```
┌─────────────────────────────────────┐
│ Type:                               │
├─────────────────────────────────────┤
│ [Autre                ▼]            │
├─────────────────────────────────────┤
│ [Randonnée en montagne]             │ ← Type personnalisé
└─────────────────────────────────────┘
```

## Code Technique

### FXML

```xml
<VBox spacing="5">
    <Label text="Type:"/>
    <ComboBox fx:id="typeCombo" prefWidth="300"/>
    <TextField fx:id="autreTypeField" 
               promptText="Entrez le type personnalisé..." 
               prefWidth="300" 
               visible="false" 
               managed="false"/>
</VBox>
```

### Contrôleur Java

#### Déclaration
```java
@FXML private ComboBox<String> typeCombo;
@FXML private TextField autreTypeField;
```

#### Configuration
```java
private void setupComboBoxes() {
    typeCombo.setItems(FXCollections.observableArrayList(
        "Sport", "Culture", "Aventure", "Gastronomie", 
        "Détente", "Éducatif", "Autre"
    ));
    
    // Listener pour afficher/cacher le champ
    typeCombo.valueProperty().addListener((obs, oldValue, newValue) -> {
        if ("Autre".equals(newValue)) {
            autreTypeField.setVisible(true);
            autreTypeField.setManaged(true);
            autreTypeField.requestFocus();
        } else {
            autreTypeField.setVisible(false);
            autreTypeField.setManaged(false);
            autreTypeField.clear();
        }
    });
}
```

#### Enregistrement
```java
private void ajouterActivite() {
    // Déterminer le type à enregistrer
    String typeAEnregistrer;
    if ("Autre".equals(typeCombo.getValue())) {
        typeAEnregistrer = autreTypeField.getText().trim();
    } else {
        typeAEnregistrer = typeCombo.getValue();
    }
    
    Activite activite = new Activite(
        nomField.getText(),
        typeAEnregistrer,  // Type personnalisé ou prédéfini
        // ... autres champs
    );
}
```

#### Validation
```java
private boolean validateFields() {
    // Validation de base
    if (typeCombo.getValue() == null) {
        showAlert(Alert.AlertType.WARNING, "Attention", 
                  "Veuillez sélectionner un type");
        return false;
    }
    
    // Validation spécifique pour "Autre"
    if ("Autre".equals(typeCombo.getValue())) {
        if (autreTypeField.getText() == null || 
            autreTypeField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Attention", 
                      "Veuillez entrer le type personnalisé");
            autreTypeField.requestFocus();
            return false;
        }
    }
    
    return true;
}
```

#### Chargement (Modification)
```java
private void fillFields(Activite activite) {
    String type = activite.getType();
    ObservableList<String> typesList = typeCombo.getItems();
    
    if (typesList.contains(type)) {
        // Type prédéfini
        typeCombo.setValue(type);
    } else {
        // Type personnalisé
        typeCombo.setValue("Autre");
        autreTypeField.setText(type);
        autreTypeField.setVisible(true);
        autreTypeField.setManaged(true);
    }
}
```

## Scénarios d'Utilisation

### Scénario 1: Créer une Activité avec Type Prédéfini

1. Partenaire clique "Ajouter"
2. Remplit le formulaire
3. Sélectionne "Gastronomie" dans Type
4. Clique "Ajouter"
5. Activité enregistrée avec type "Gastronomie"

### Scénario 2: Créer une Activité avec Type Personnalisé

1. Partenaire clique "Ajouter"
2. Remplit le formulaire
3. Sélectionne "Autre" dans Type
4. TextField apparaît
5. Entre "Randonnée en montagne"
6. Clique "Ajouter"
7. Activité enregistrée avec type "Randonnée en montagne"

### Scénario 3: Modifier une Activité avec Type Personnalisé

1. Partenaire sélectionne une activité avec type "Randonnée"
2. Le formulaire se remplit:
   - Type ComboBox: "Autre"
   - TextField: "Randonnée" (visible)
3. Partenaire peut modifier le type personnalisé
4. Ou changer pour un type prédéfini

### Scénario 4: Validation

**Cas 1: Oubli de saisir le type personnalisé**
```
1. Sélectionne "Autre"
2. Laisse le TextField vide
3. Clique "Ajouter"
4. Message: "Veuillez entrer le type personnalisé"
5. Focus sur le TextField
```

**Cas 2: Changement d'avis**
```
1. Sélectionne "Autre"
2. TextField apparaît
3. Change d'avis, sélectionne "Sport"
4. TextField disparaît automatiquement
5. Contenu du TextField effacé
```

## Base de Données

### Avant
```sql
INSERT INTO activite (nom, type, ...) 
VALUES ('Activité 1', 'Sport', ...);
```

### Après (Type Personnalisé)
```sql
INSERT INTO activite (nom, type, ...) 
VALUES ('Activité 1', 'Randonnée en montagne', ...);
```

### Requête pour Voir les Types Personnalisés
```sql
SELECT DISTINCT type 
FROM activite 
WHERE type NOT IN ('Sport', 'Culture', 'Aventure', 
                   'Gastronomie', 'Détente', 'Éducatif')
ORDER BY type;
```

## Affichage Côté Client

Les clients verront le type personnalisé tel quel:

```
┌─────────────────────────────────────┐
│ ranim                               │
│ Type: Randonnée en montagne         │ ← Type personnalisé
│ Lieu: Zaghouan                      │
│ Date: 2026-02-27                    │
└─────────────────────────────────────┘
```

## Avantages

### Pour le Partenaire
- ✅ Flexibilité totale
- ✅ Pas limité aux types prédéfinis
- ✅ Peut créer des types uniques
- ✅ Interface intuitive

### Pour le Client
- ✅ Descriptions plus précises
- ✅ Meilleure compréhension de l'activité
- ✅ Types variés et originaux

### Pour le Système
- ✅ Pas de modification de la base de données
- ✅ Compatibilité avec l'existant
- ✅ Facile à maintenir

## Tests

### Test 1: Affichage du TextField
1. Ouvrir "Gestion Activités"
2. Sélectionner "Autre" dans Type
3. Vérifier: TextField apparaît
4. Vérifier: TextField a le focus

### Test 2: Masquage du TextField
1. Sélectionner "Autre"
2. TextField apparaît
3. Sélectionner "Sport"
4. Vérifier: TextField disparaît
5. Vérifier: Contenu effacé

### Test 3: Enregistrement Type Personnalisé
1. Créer une activité
2. Sélectionner "Autre"
3. Entrer "Yoga"
4. Cliquer "Ajouter"
5. Vérifier en base: type = "Yoga"

### Test 4: Validation
1. Sélectionner "Autre"
2. Laisser TextField vide
3. Cliquer "Ajouter"
4. Vérifier: Message d'erreur
5. Vérifier: Focus sur TextField

### Test 5: Modification
1. Créer activité avec type "Randonnée"
2. Sélectionner l'activité
3. Vérifier: ComboBox = "Autre"
4. Vérifier: TextField = "Randonnée"
5. Modifier en "Trekking"
6. Sauvegarder
7. Vérifier en base: type = "Trekking"

## Améliorations Futures

### 1. Historique des Types Personnalisés
```java
// Mémoriser les types personnalisés utilisés
Set<String> typesPersonnalises = new HashSet<>();

// Les ajouter au ComboBox
typeCombo.getItems().addAll(typesPersonnalises);
```

### 2. Auto-complétion
```java
// Suggérer des types similaires pendant la saisie
autreTypeField.textProperty().addListener((obs, old, newVal) -> {
    // Rechercher types similaires
    // Afficher suggestions
});
```

### 3. Validation Avancée
```java
// Limiter la longueur
if (autreTypeField.getText().length() > 50) {
    // Erreur
}

// Interdire caractères spéciaux
if (!autreTypeField.getText().matches("[a-zA-ZÀ-ÿ\\s]+")) {
    // Erreur
}
```

## Résumé

✅ Option "Autre" ajoutée au ComboBox Type
✅ TextField apparaît automatiquement si "Autre" sélectionné
✅ Type personnalisé enregistré dans la base de données
✅ Validation: TextField ne peut pas être vide
✅ Modification: Détecte et affiche les types personnalisés
✅ Interface intuitive et fluide
