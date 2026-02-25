# 🚫 Guide d'Annulation de Demande de Participation

## 📋 Vue d'ensemble

Le système permet maintenant aux clients d'annuler leur demande de participation **UNIQUEMENT** si elle est encore en attente (statut `EN_ATTENTE`). Une fois que le partenaire a accepté ou refusé la demande, l'annulation n'est plus possible.

---

## ✨ Fonctionnalités Ajoutées

### 1. Bouton "Annuler Demande"
- **Emplacement**: Interface client (ActivitesClient.fxml)
- **Visibilité**: Visible uniquement quand le statut est `EN_ATTENTE`
- **Style**: Bouton rouge (btn-danger) pour indiquer une action destructive

### 2. Logique d'Annulation
- Vérification du statut de la demande
- Confirmation avant annulation
- Suppression de la demande de la base de données
- Réinitialisation de l'interface

---

## 🎯 Règles d'Affichage du Bouton

### ✅ Bouton VISIBLE et ACTIF
```
Statut: EN_ATTENTE
État: Le partenaire n'a pas encore répondu
Action: Le client peut annuler sa demande
```

### ❌ Bouton CACHÉ
```
Statut: ACCEPTEE
État: Le partenaire a accepté la demande
Raison: Trop tard pour annuler, contacter le partenaire directement

Statut: REFUSEE
État: Le partenaire a refusé la demande
Raison: Pas besoin d'annuler, déjà refusée

Statut: Aucune demande
État: Pas de demande envoyée
Raison: Rien à annuler
```

---

## 🔄 Flux d'Utilisation

### Scénario 1: Annulation Réussie
```
1. Client envoie une demande
   └─> Statut: EN_ATTENTE
   └─> Bouton "Annuler Demande" apparaît

2. Client clique sur "Annuler Demande"
   └─> Popup de confirmation s'affiche

3. Client confirme l'annulation
   └─> Demande supprimée de la base de données
   └─> Message de succès affiché
   └─> Bouton "Envoyer Demande" réapparaît
   └─> Client peut envoyer une nouvelle demande
```

### Scénario 2: Tentative d'Annulation Après Acceptation
```
1. Client envoie une demande
   └─> Statut: EN_ATTENTE

2. Partenaire accepte la demande
   └─> Statut: ACCEPTEE
   └─> Bouton "Annuler Demande" disparaît automatiquement
   └─> Bouton "Payer" apparaît

3. Si le client essaie d'annuler (impossible via l'interface)
   └─> Message: "Votre demande a déjà été acceptée"
   └─> Suggestion: Contacter le partenaire directement
```

### Scénario 3: Tentative d'Annulation Après Refus
```
1. Client envoie une demande
   └─> Statut: EN_ATTENTE

2. Partenaire refuse la demande
   └─> Statut: REFUSEE
   └─> Bouton "Annuler Demande" disparaît
   └─> Bouton "Réessayer" apparaît

3. Pas besoin d'annuler
   └─> Client peut directement envoyer une nouvelle demande
```

---

## 💻 Implémentation Technique

### Fichiers Modifiés

#### 1. `ActivitesClient.fxml`
```xml
<Button fx:id="annulerBtn" text="Annuler Demande" 
        onAction="#annulerDemande" 
        styleClass="btn-danger" 
        prefWidth="150" 
        visible="false" 
        managed="false"/>
```

#### 2. `ActivitesClientController.java`
```java
@FXML private Button annulerBtn;

@FXML
private void annulerDemande() {
    // 1. Vérifier qu'une activité est sélectionnée
    // 2. Récupérer la demande du client
    // 3. Vérifier que le statut est EN_ATTENTE
    // 4. Demander confirmation
    // 5. Supprimer la demande
    // 6. Réinitialiser l'interface
}
```

#### 3. `checkDemandeStatus()` - Logique d'affichage
```java
case "EN_ATTENTE":
    participerBtn.setDisable(true);
    annulerBtn.setVisible(true);      // ✅ Afficher le bouton
    annulerBtn.setManaged(true);
    annulerBtn.setDisable(false);
    payerBtn.setDisable(true);
    break;

case "ACCEPTEE":
case "REFUSEE":
    annulerBtn.setVisible(false);     // ❌ Cacher le bouton
    annulerBtn.setManaged(false);
    break;
```

#### 4. `style.css` - Style du bouton
```css
.btn-danger {
    -fx-background-color: #EF4444;
    -fx-text-fill: white;
    -fx-padding: 10 20;
    -fx-cursor: hand;
    -fx-background-radius: 6px;
    -fx-font-weight: 600;
    -fx-font-size: 14px;
}

.btn-danger:hover {
    -fx-background-color: #DC2626;
}

.btn-danger:pressed {
    -fx-background-color: #B91C1C;
}
```

---

## 🔒 Sécurité et Validation

### Vérifications Effectuées
1. ✅ Activité sélectionnée
2. ✅ Demande existe
3. ✅ Statut = EN_ATTENTE
4. ✅ Confirmation utilisateur
5. ✅ Gestion des erreurs SQL

### Messages d'Erreur
```java
// Pas de demande trouvée
"Aucune demande trouvée pour cette activité"

// Demande déjà acceptée
"Votre demande a déjà été acceptée par le partenaire.
Vous ne pouvez plus l'annuler.
Si vous ne souhaitez plus participer, veuillez contacter le partenaire directement."

// Demande déjà refusée
"Votre demande a déjà été refusée.
Vous pouvez envoyer une nouvelle demande si vous le souhaitez."
```

---

## 🎨 Interface Utilisateur

### États des Boutons

| Statut Demande | Bouton "Envoyer Demande" | Bouton "Annuler Demande" | Bouton "Payer" |
|----------------|--------------------------|--------------------------|----------------|
| Aucune demande | ✅ Actif | ❌ Caché | ❌ Désactivé |
| EN_ATTENTE | ⏳ Désactivé (En attente) | ✅ Visible et Actif | ❌ Désactivé |
| ACCEPTEE | ✅ Désactivé (Acceptée) | ❌ Caché | ✅ Actif |
| REFUSEE | ❌ Actif (Réessayer) | ❌ Caché | ❌ Désactivé |
| ACCEPTEE + Payé | ✅ Désactivé (Payé) | ❌ Caché | ❌ Désactivé |

---

## 📝 Popup de Confirmation

### Contenu
```
Titre: "Confirmer l'annulation"
Header: "Annuler votre demande de participation"

Message:
"Êtes-vous sûr de vouloir annuler votre demande pour l'activité:

• [Nom de l'activité]
• [Lieu]
• [Date]

Cette action est irréversible."

Boutons: [OK] [Annuler]
```

---

## 🧪 Tests à Effectuer

### Test 1: Annulation Normale
1. Se connecter en tant que client
2. Sélectionner une activité
3. Envoyer une demande
4. Vérifier que le bouton "Annuler Demande" apparaît
5. Cliquer sur "Annuler Demande"
6. Confirmer l'annulation
7. Vérifier que la demande est supprimée
8. Vérifier que le bouton "Envoyer Demande" réapparaît

### Test 2: Annulation Impossible (Acceptée)
1. Se connecter en tant que client
2. Envoyer une demande
3. Se connecter en tant que partenaire
4. Accepter la demande
5. Revenir en tant que client
6. Vérifier que le bouton "Annuler Demande" a disparu
7. Vérifier que le bouton "Payer" est actif

### Test 3: Annulation Impossible (Refusée)
1. Se connecter en tant que client
2. Envoyer une demande
3. Se connecter en tant que partenaire
4. Refuser la demande
5. Revenir en tant que client
6. Vérifier que le bouton "Annuler Demande" a disparu
7. Vérifier que le bouton "Réessayer" est actif

### Test 4: Confirmation d'Annulation
1. Envoyer une demande
2. Cliquer sur "Annuler Demande"
3. Cliquer sur "Annuler" dans la popup
4. Vérifier que la demande n'est PAS supprimée
5. Cliquer à nouveau sur "Annuler Demande"
6. Cliquer sur "OK" dans la popup
7. Vérifier que la demande EST supprimée

---

## 🔄 Recompilation

Pour appliquer les modifications:

```bash
mvn clean compile
mvn javafx:run
```

---

## ✅ Résumé

### Ce qui a été ajouté:
1. ✅ Bouton "Annuler Demande" dans l'interface client
2. ✅ Méthode `annulerDemande()` dans le contrôleur
3. ✅ Logique d'affichage conditionnelle dans `checkDemandeStatus()`
4. ✅ Style CSS pour le bouton (btn-danger)
5. ✅ Popup de confirmation
6. ✅ Validation du statut
7. ✅ Gestion des erreurs

### Règle principale:
**Le client peut annuler sa demande UNIQUEMENT si le statut est EN_ATTENTE.**

Une fois que le partenaire a pris une décision (acceptation ou refus), l'annulation n'est plus possible via l'interface.

---

## 📞 Support

Si vous rencontrez des problèmes:
1. Vérifiez que la demande est bien en statut `EN_ATTENTE`
2. Vérifiez les logs de la console
3. Vérifiez que la base de données est accessible
4. Recompilez le projet si nécessaire
