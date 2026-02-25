# 🔔 Guide du Système de Notifications Avancé

## 📋 Vue d'ensemble

Un système complet de notifications en temps réel pour les clients et partenaires, permettant de suivre:
- 🔔 Nouvelles demandes de participation (Partenaire)
- ✅ Acceptations de demandes (Client)
- ❌ Refus de demandes (Client)
- 💰 Paiements effectués (Partenaire)
- 🚫 Annulations de demandes (Partenaire)

---

## 🗄️ Structure de la Base de Données

### Table `notification`

```sql
CREATE TABLE notification (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    user_type VARCHAR(20) NOT NULL,      -- 'CLIENT' ou 'PARTENAIRE'
    type VARCHAR(50) NOT NULL,            -- Type de notification
    titre VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    lue BOOLEAN DEFAULT FALSE,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    activite_id INT DEFAULT NULL,
    demande_id INT DEFAULT NULL,
    
    FOREIGN KEY (activite_id) REFERENCES activite(id) ON DELETE CASCADE,
    FOREIGN KEY (demande_id) REFERENCES participation_demande(id) ON DELETE CASCADE
);
```

### Types de Notifications

| Type | Destinataire | Déclencheur |
|------|--------------|-------------|
| NOUVELLE_DEMANDE | Partenaire | Client envoie une demande |
| ACCEPTATION | Client | Partenaire accepte la demande |
| REFUS | Client | Partenaire refuse la demande |
| PAIEMENT | Partenaire | Client effectue le paiement |
| ANNULATION | Partenaire | Client annule sa demande |

---

## 📁 Fichiers Créés

### 1. Entité `Notification.java`
```
src/main/java/com/pi/entities/Notification.java
```

**Propriétés:**
- id: Identifiant unique
- userId: ID de l'utilisateur (client ou partenaire)
- userType: Type d'utilisateur ("CLIENT" ou "PARTENAIRE")
- type: Type de notification
- titre: Titre court de la notification
- message: Message détaillé
- lue: Statut de lecture (true/false)
- dateCreation: Date et heure de création
- activiteId: ID de l'activité concernée
- demandeId: ID de la demande concernée

### 2. Service `NotificationService.java`
```
src/main/java/com/pi/entity/NotificationService.java
```

**Méthodes principales:**
- `ajouter()`: Créer une notification
- `getByUser()`: Récupérer les notifications d'un utilisateur
- `getUnreadByUser()`: Récupérer les notifications non lues
- `countUnread()`: Compter les notifications non lues
- `marquerCommeLue()`: Marquer une notification comme lue
- `marquerToutesCommeLues()`: Marquer toutes comme lues
- `supprimerAnciennesNotifications()`: Nettoyer les anciennes notifications

### 3. Gestionnaire `NotificationManager.java`
```
src/main/java/com/pi/utils/NotificationManager.java
```

**Méthodes utilitaires:**
- `creerNotificationNouvelleDemande()`: Nouvelle demande → Partenaire
- `creerNotificationAcceptation()`: Acceptation → Client
- `creerNotificationRefus()`: Refus → Client
- `creerNotificationPaiement()`: Paiement → Partenaire
- `creerNotificationAnnulation()`: Annulation → Partenaire
- `getNombreNotificationsNonLues()`: Compter les non lues
- `marquerToutesCommeLues()`: Marquer toutes comme lues

### 4. Script SQL
```
CREATE_TABLE_NOTIFICATION.sql
```

---

## 🔧 Installation

### Étape 1: Créer la Table
```sql
-- Exécuter dans MySQL
mysql -u root -p java < CREATE_TABLE_NOTIFICATION.sql
```

Ou manuellement dans phpMyAdmin/MySQL Workbench:
```sql
CREATE TABLE notification (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    user_type VARCHAR(20) NOT NULL,
    type VARCHAR(50) NOT NULL,
    titre VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    lue BOOLEAN DEFAULT FALSE,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    activite_id INT DEFAULT NULL,
    demande_id INT DEFAULT NULL
);
```

### Étape 2: Vérifier la Table
```sql
DESCRIBE notification;
SELECT * FROM notification;
```

### Étape 3: Compiler le Projet
```bash
mvn clean compile
```

---

## 🔗 Intégration dans le Code Existant

### 1. Dans `ActivitesClientController.java` - Envoi de Demande

**Modifier la méthode `envoyerDemande()`:**

```java
@FXML
private void envoyerDemande() {
    // ... code existant ...
    
    try {
        ParticipationDemande demande = new ParticipationDemande(
            selectedActivite.getId(),
            clientId,
            nomClientField.getText(),
            emailClientField.getText(),
            telephoneClientField.getText()
        );
        
        demandeService.ajouter(demande);
        
        // ✅ AJOUTER: Créer notification pour le partenaire
        NotificationManager.creerNotificationNouvelleDemande(
            selectedActivite.getPartenaireId(),
            demande,
            selectedActivite
        );
        
        // Envoyer email au partenaire
        envoyerEmailNouvelleDemandeAuPartenaire(demande, selectedActivite);
        
        showAlert(Alert.AlertType.INFORMATION, "Succès", "Demande envoyée avec succès!");
        
    } catch (SQLException e) {
        showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de l'envoi: " + e.getMessage());
    }
}
```

### 2. Dans `ParticipantsController.java` - Acceptation/Refus

**Modifier la méthode `accepterDemande()`:**

```java
@FXML
private void accepterDemande() {
    // ... code existant ...
    
    try {
        demande.setStatut("ACCEPTEE");
        demandeService.modifier(demande);
        
        // ✅ AJOUTER: Créer notification pour le client
        NotificationManager.creerNotificationAcceptation(
            demande.getClientId(),
            demande,
            activite
        );
        
        // Envoyer email au client
        envoyerEmailAcceptation(demande, activite);
        
        showAlert(Alert.AlertType.INFORMATION, "Succès", "Demande acceptée!");
        
    } catch (SQLException e) {
        showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
    }
}
```

**Modifier la méthode `refuserDemande()`:**

```java
@FXML
private void refuserDemande() {
    // ... code existant ...
    
    try {
        demande.setStatut("REFUSEE");
        demandeService.modifier(demande);
        
        // ✅ AJOUTER: Créer notification pour le client
        NotificationManager.creerNotificationRefus(
            demande.getClientId(),
            demande,
            activite
        );
        
        // Envoyer email au client
        envoyerEmailRefus(demande, activite);
        
        showAlert(Alert.AlertType.INFORMATION, "Succès", "Demande refusée!");
        
    } catch (SQLException e) {
        showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
    }
}
```

### 3. Dans `InterfacePaiementController.java` - Paiement

**Modifier la méthode de paiement:**

```java
private void effectuerPaiement() {
    // ... code existant ...
    
    try {
        // Créer le paiement
        paiementService.ajouter(paiement);
        
        // Mettre à jour la demande
        demande.setPaiementEffectue(true);
        demandeService.modifier(demande);
        
        // ✅ AJOUTER: Créer notification pour le partenaire
        NotificationManager.creerNotificationPaiement(
            activite.getPartenaireId(),
            demande,
            activite,
            paiement.getMontant()
        );
        
        showAlert(Alert.AlertType.INFORMATION, "Succès", "Paiement effectué!");
        
    } catch (SQLException e) {
        showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
    }
}
```

### 4. Dans `ActivitesClientController.java` - Annulation

**Modifier la méthode `annulerDemande()`:**

```java
@FXML
private void annulerDemande() {
    // ... code existant ...
    
    confirmAlert.showAndWait().ifPresent(response -> {
        if (response == ButtonType.OK) {
            try {
                // ✅ AJOUTER: Créer notification pour le partenaire AVANT suppression
                NotificationManager.creerNotificationAnnulation(
                    selectedActivite.getPartenaireId(),
                    demandeFinal,
                    selectedActivite
                );
                
                // Supprimer la demande
                demandeService.supprimer(demandeFinal.getId());
                
                showAlert(Alert.AlertType.INFORMATION, "Succès", "Demande annulée!");
                
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
            }
        }
    });
}
```

---

## 🎨 Interface Utilisateur - Badge de Notifications

### Ajouter un Badge dans le Header

**Dans `ActivitesClient.fxml` et `GestionActivitesPartenaire.fxml`:**

```xml
<HBox alignment="CENTER_LEFT" spacing="20">
    <Label text="Activités Disponibles" style="-fx-font-size: 24px; -fx-font-weight: bold;"/>
    <Region HBox.hgrow="ALWAYS"/>
    
    <!-- Badge de notifications -->
    <HBox alignment="CENTER" spacing="10" style="-fx-cursor: hand;" onMouseClicked="#ouvrirNotifications">
        <Label text="🔔" style="-fx-font-size: 24px;"/>
        <Label fx:id="notificationBadge" text="0" 
               style="-fx-background-color: #EF4444; -fx-text-fill: white; -fx-padding: 2 8; -fx-background-radius: 10; -fx-font-weight: bold;"
               visible="false" managed="false"/>
    </HBox>
    
    <Label fx:id="welcomeClientLabel" style="-fx-text-fill: #6B7280; -fx-font-size: 14px; -fx-font-weight: 600;"/>
</HBox>
```

### Ajouter dans le Contrôleur

```java
@FXML private Label notificationBadge;

@FXML
public void initialize() {
    // ... code existant ...
    
    // Charger le nombre de notifications
    chargerNotifications();
}

private void chargerNotifications() {
    user currentUser = SessionManager.getCurrentUser();
    if (currentUser != null) {
        int count = NotificationManager.getNombreNotificationsNonLues(
            currentUser.getId(),
            "CLIENT" // ou "PARTENAIRE" selon l'interface
        );
        
        if (count > 0) {
            notificationBadge.setText(String.valueOf(count));
            notificationBadge.setVisible(true);
            notificationBadge.setManaged(true);
        } else {
            notificationBadge.setVisible(false);
            notificationBadge.setManaged(false);
        }
    }
}

@FXML
private void ouvrirNotifications() {
    // Ouvrir une popup ou une nouvelle fenêtre avec les notifications
    // À implémenter selon vos besoins
    System.out.println("Ouverture des notifications...");
}
```

---

## 📊 Exemples de Notifications

### Pour le Client

#### Acceptation
```
Titre: ✅ Demande acceptée !
Message: Votre demande pour "Go Trip - Zaghouan" a été acceptée. 
         Vous pouvez maintenant procéder au paiement.
Type: ACCEPTATION
```

#### Refus
```
Titre: ❌ Demande refusée
Message: Votre demande pour "Amine - Zaghouan" a été refusée. 
         Consultez d'autres activités disponibles.
Type: REFUS
```

### Pour le Partenaire

#### Nouvelle Demande
```
Titre: 🔔 Nouvelle demande de participation
Message: Sara Bennejma souhaite participer à votre activité "Go Trip - Zaghouan"
Type: NOUVELLE_DEMANDE
```

#### Paiement
```
Titre: 💰 Paiement reçu
Message: Sara Bennejma a payé 150.00 TND pour "Go Trip - Zaghouan"
Type: PAIEMENT
```

#### Annulation
```
Titre: 🚫 Demande annulée
Message: Sara Bennejma a annulé sa demande pour "Go Trip - Zaghouan"
Type: ANNULATION
```

---

## 🧪 Tests à Effectuer

### Test 1: Nouvelle Demande
```
1. Client envoie une demande
2. Vérifier dans la base: notification créée pour le partenaire
3. Vérifier le badge: +1 notification non lue
```

### Test 2: Acceptation
```
1. Partenaire accepte une demande
2. Vérifier dans la base: notification créée pour le client
3. Client rafraîchit: badge affiche +1
```

### Test 3: Refus
```
1. Partenaire refuse une demande
2. Vérifier dans la base: notification créée pour le client
3. Client rafraîchit: badge affiche +1
```

### Test 4: Paiement
```
1. Client effectue un paiement
2. Vérifier dans la base: notification créée pour le partenaire
3. Partenaire rafraîchit: badge affiche +1
```

### Test 5: Annulation
```
1. Client annule sa demande
2. Vérifier dans la base: notification créée pour le partenaire
3. Partenaire rafraîchit: badge affiche +1
```

---

## 🔄 Flux Complet

### Scénario: Demande → Acceptation → Paiement

```
1. Client envoie demande
   └─> Notification créée pour Partenaire (NOUVELLE_DEMANDE)
   └─> Badge Partenaire: +1

2. Partenaire accepte
   └─> Notification créée pour Client (ACCEPTATION)
   └─> Badge Client: +1

3. Client paie
   └─> Notification créée pour Partenaire (PAIEMENT)
   └─> Badge Partenaire: +1

Total notifications:
- Partenaire: 2 (nouvelle demande + paiement)
- Client: 1 (acceptation)
```

---

## 📝 Requêtes SQL Utiles

### Voir toutes les notifications
```sql
SELECT * FROM notification ORDER BY date_creation DESC;
```

### Notifications non lues d'un client
```sql
SELECT * FROM notification 
WHERE user_id=1 AND user_type='CLIENT' AND lue=false 
ORDER BY date_creation DESC;
```

### Compter les notifications par type
```sql
SELECT type, COUNT(*) as nombre 
FROM notification 
GROUP BY type;
```

### Marquer toutes comme lues
```sql
UPDATE notification 
SET lue=true 
WHERE user_id=1 AND user_type='CLIENT';
```

### Supprimer les anciennes (>30 jours)
```sql
DELETE FROM notification 
WHERE date_creation < DATE_SUB(NOW(), INTERVAL 30 DAY);
```

---

## ✅ Checklist d'Implémentation

### Base de Données
- [ ] Table `notification` créée
- [ ] Index ajoutés
- [ ] Foreign keys configurées

### Classes Java
- [ ] `Notification.java` créée
- [ ] `NotificationService.java` créée
- [ ] `NotificationManager.java` créée

### Intégration
- [ ] Notification lors de l'envoi de demande
- [ ] Notification lors de l'acceptation
- [ ] Notification lors du refus
- [ ] Notification lors du paiement
- [ ] Notification lors de l'annulation

### Interface
- [ ] Badge de notifications ajouté
- [ ] Compteur de notifications non lues
- [ ] Popup/fenêtre de notifications (optionnel)

### Tests
- [ ] Test création notification
- [ ] Test comptage non lues
- [ ] Test marquage comme lue
- [ ] Test suppression anciennes

---

## 🚀 Améliorations Futures

1. **Notifications en Temps Réel**
   - WebSocket pour mise à jour automatique
   - Pas besoin de rafraîchir la page

2. **Sons et Animations**
   - Son lors d'une nouvelle notification
   - Animation du badge

3. **Filtres et Recherche**
   - Filtrer par type
   - Rechercher dans les notifications

4. **Historique**
   - Archiver les anciennes notifications
   - Statistiques des notifications

5. **Préférences**
   - Activer/désactiver certains types
   - Choisir le mode de notification (email, app, les deux)

---

## 📞 Support

Pour toute question sur le système de notifications:
1. Vérifier que la table existe: `DESCRIBE notification;`
2. Vérifier les logs de la console
3. Tester les requêtes SQL manuellement
4. Recompiler le projet si nécessaire

---

## ✨ Résumé

Le système de notifications permet de:
- ✅ Notifier les partenaires des nouvelles demandes
- ✅ Notifier les clients des acceptations/refus
- ✅ Notifier les partenaires des paiements
- ✅ Notifier les partenaires des annulations
- ✅ Afficher un badge avec le nombre de notifications non lues
- ✅ Marquer les notifications comme lues
- ✅ Nettoyer automatiquement les anciennes notifications

C'est un système complet, extensible et facile à maintenir!
