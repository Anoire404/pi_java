# 📧 Système de Mailing Client ↔ Partenaire

## 📋 Vue d'ensemble

Le système permet l'envoi automatique d'emails entre clients et partenaires lors des différentes étapes du processus de participation aux activités.

---

## 🔄 Flux de Communication

### 1️⃣ Client → Partenaire (Nouvelle Demande)
```
Client envoie une demande de participation
    ↓
Demande enregistrée dans la base de données (statut: EN_ATTENTE)
    ↓
Email automatique envoyé au partenaire
    ↓
Partenaire reçoit une notification avec les détails
```

### 2️⃣ Partenaire → Client (Acceptation)
```
Partenaire accepte la demande
    ↓
Statut mis à jour: ACCEPTEE
    ↓
Email automatique envoyé au client
    ↓
Client reçoit une notification d'acceptation
    ↓
Client peut procéder au paiement
```

### 3️⃣ Partenaire → Client (Refus)
```
Partenaire refuse la demande
    ↓
Statut mis à jour: REFUSEE
    ↓
Email automatique envoyé au client
    ↓
Client reçoit une notification de refus
    ↓
Client peut envoyer une nouvelle demande
```

---

## 📨 Types d'Emails

### Email 1: Nouvelle Demande (Client → Partenaire)

**Déclencheur**: Client clique sur "Envoyer Demande"

**Destinataire**: Partenaire de l'activité

**Contenu**:
- Informations du client (nom, email, téléphone)
- Détails de l'activité (nom, lieu, date)
- Appel à l'action (accepter ou refuser)

**Template**: 
- HTML: `createNewDemandeEmailHtmlForPartenaire()`
- Texte: `createNewDemandeEmailForPartenaire()`

**Fichier**: `EmailService.java`

### Email 2: Acceptation (Partenaire → Client)

**Déclencheur**: Partenaire clique sur "Accepter"

**Destinataire**: Client ayant fait la demande

**Contenu**:
- Confirmation d'acceptation
- Détails de l'activité (nom, lieu, date, prix)
- Informations du partenaire (nom, email, téléphone)
- Instructions pour le paiement

**Template**:
- HTML: `createAcceptanceEmailHtml()` (vert)
- Texte: `createAcceptanceEmailBody()`

**Fichier**: `EmailService.java`

### Email 3: Refus (Partenaire → Client)

**Déclencheur**: Partenaire clique sur "Refuser"

**Destinataire**: Client ayant fait la demande

**Contenu**:
- Notification de refus
- Détails de l'activité
- Raisons possibles du refus
- Informations du partenaire pour contact
- Suggestions (consulter d'autres activités)

**Template**:
- HTML: `createRejectionEmailHtml()` (rouge)
- Texte: `createRejectionEmailBody()`

**Fichier**: `EmailService.java`

---

## 🔧 Implémentation Technique

### Architecture

```
Client Interface (ActivitesClientController)
    ↓
    envoyerDemande()
    ↓
    ParticipationDemandeService.ajouter()
    ↓
    envoyerEmailNouvelleDemandeAuPartenaire()
    ↓
    EmailService.sendHtmlEmail()
    ↓
    Gmail SMTP Server
    ↓
    Partenaire reçoit l'email
```

### Fichiers Impliqués

#### 1. `ActivitesClientController.java`
```java
@FXML
private void envoyerDemande() {
    // 1. Valider les champs
    // 2. Créer la demande
    // 3. Enregistrer dans la BD
    // 4. Envoyer email au partenaire
    envoyerEmailNouvelleDemandeAuPartenaire(demande, selectedActivite);
}

private void envoyerEmailNouvelleDemandeAuPartenaire(
    ParticipationDemande demande, 
    Activite activite
) {
    new Thread(() -> {
        String partenaireEmail = activite.getPartenaireEmail();
        
        if (partenaireEmail != null && !partenaireEmail.isEmpty()) {
            String htmlBody = EmailService.createNewDemandeEmailHtmlForPartenaire(...);
            EmailService.sendHtmlEmail(partenaireEmail, subject, htmlBody);
        }
    }).start();
}
```

#### 2. `ParticipantsController.java`
```java
@FXML
private void accepterDemande() {
    // 1. Mettre à jour le statut
    demande.setStatut("ACCEPTEE");
    demandeService.modifier(demande);
    
    // 2. Envoyer email au client
    envoyerEmailAcceptation(demande, activite);
}

@FXML
private void refuserDemande() {
    // 1. Mettre à jour le statut
    demande.setStatut("REFUSEE");
    demandeService.modifier(demande);
    
    // 2. Envoyer email au client
    envoyerEmailRefus(demande, activite);
}
```

#### 3. `ActiviteService.java`
```java
public List<Activite> getAllWithPartenaireInfo() throws SQLException {
    String query = "SELECT a.*, " +
                  "COALESCE(p.nom_entreprise, 'Non disponible') as partenaire_nom, " +
                  "COALESCE(u.email, '') as partenaire_email, " +
                  "COALESCE(p.responsable_telephone, 'Non disponible') as partenaire_telephone " +
                  "FROM activite a " +
                  "LEFT JOIN partenaire p ON a.partenaire_id = p.id " +
                  "LEFT JOIN users u ON p.user_id = u.id " +
                  "WHERE a.date_activite >= CURDATE()";
    // ...
}
```

**IMPORTANT**: Le JOIN avec la table `users` est essentiel pour récupérer l'email du partenaire!

#### 4. `EmailService.java`
```java
// Configuration
private static Properties loadEmailConfig() {
    // Charge depuis email.properties
}

// Envoi d'email
public static boolean sendHtmlEmail(String to, String subject, String htmlBody) {
    // Utilise JavaMail API
    // SMTP: smtp.gmail.com:587
    // TLS activé
}

// Templates d'emails
public static String createNewDemandeEmailHtmlForPartenaire(...) { }
public static String createAcceptanceEmailHtml(...) { }
public static String createRejectionEmailHtml(...) { }
```

---

## 🗄️ Structure Base de Données

### Tables Nécessaires

```sql
-- Table users (contient les emails)
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL,
    name VARCHAR(100),
    prenom VARCHAR(100),
    num BIGINT,
    password VARCHAR(255),
    role VARCHAR(50)
);

-- Table partenaire (lié à users)
CREATE TABLE partenaire (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    nom_entreprise VARCHAR(255),
    responsable_telephone VARCHAR(20),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Table activite (lié à partenaire)
CREATE TABLE activite (
    id INT PRIMARY KEY AUTO_INCREMENT,
    partenaire_id INT,
    nom VARCHAR(255),
    type VARCHAR(100),
    lieu VARCHAR(255),
    date_activite DATE,
    prix DOUBLE,
    nombre_places INT,
    places_disponibles INT,
    FOREIGN KEY (partenaire_id) REFERENCES partenaire(id)
);

-- Table participation_demande
CREATE TABLE participation_demande (
    id INT PRIMARY KEY AUTO_INCREMENT,
    activite_id INT,
    client_id INT,
    client_nom VARCHAR(255),
    client_email VARCHAR(255),
    client_telephone VARCHAR(20),
    statut VARCHAR(50),
    date_demande DATETIME,
    paiement_effectue BOOLEAN,
    FOREIGN KEY (activite_id) REFERENCES activite(id),
    FOREIGN KEY (client_id) REFERENCES users(id)
);
```

### Requête JOIN Critique

```sql
-- Cette requête récupère l'email du partenaire
SELECT 
    a.*,
    p.nom_entreprise as partenaire_nom,
    u.email as partenaire_email,
    p.responsable_telephone as partenaire_telephone
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id
LEFT JOIN users u ON p.user_id = u.id
WHERE a.date_activite >= CURDATE();
```

**Clé du succès**: Le `user_id` dans la table `partenaire` doit correspondre à un `id` valide dans la table `users`.

---

## ⚙️ Configuration Email

### Fichier: `src/main/resources/email.properties`

```properties
# Configuration SMTP Gmail
mail.smtp.host=smtp.gmail.com
mail.smtp.port=587
mail.smtp.auth=true
mail.smtp.starttls.enable=true
mail.smtp.ssl.protocols=TLSv1.2

# Identifiants
mail.from=rahmabenali17@gmail.com
mail.password=daaxtdckehzwdegk

# Nom d'affichage
mail.display.name=Nexora

# Debug (true pour voir les logs détaillés)
mail.debug=false
```

### Génération du Mot de Passe d'Application Gmail

1. Aller sur https://myaccount.google.com/security
2. Activer la validation en 2 étapes
3. Aller dans "Mots de passe des applications"
4. Générer un nouveau mot de passe pour "Mail"
5. Copier le mot de passe (16 caractères)
6. Le coller dans `email.properties`

---

## 🎨 Design des Emails

### Email d'Acceptation (Vert)
- Couleur principale: `#4CAF50` (vert)
- Icône: ✅
- Sections:
  - Header vert avec titre
  - Détails de l'activité (fond bleu clair)
  - Informations du partenaire (fond orange clair)
  - Prochaines étapes (fond vert clair)
  - Avertissement important (fond rouge clair)
  - Bouton d'action vert

### Email de Refus (Rouge)
- Couleur principale: `#EF4444` (rouge)
- Icône: ❌
- Sections:
  - Header rouge avec titre
  - Détails de l'activité (fond rouge clair)
  - Informations du partenaire (fond orange clair)
  - Raisons possibles (fond rouge clair)
  - Que faire maintenant (fond bleu clair)
  - Bouton d'action bleu

### Email Nouvelle Demande (Bleu)
- Couleur principale: `#3B82F6` (bleu)
- Icône: 🔔
- Sections:
  - Header bleu avec titre
  - Informations du client (fond bleu clair)
  - Détails de l'activité (fond vert clair)
  - Action requise (fond orange clair)
  - Avertissement important (fond rouge clair)
  - Bouton d'action bleu

---

## 🧪 Tests

### Test 1: Email Nouvelle Demande

1. Se connecter en tant que client
2. Sélectionner une activité
3. Remplir les informations
4. Cliquer sur "Envoyer Demande"
5. Vérifier les logs:
   ```
   📧 Envoi de l'email au partenaire: partenaire@example.com
   ✅ Email envoyé au partenaire avec succès
   ```
6. Vérifier la boîte email du partenaire

### Test 2: Email Acceptation

1. Se connecter en tant que partenaire
2. Aller dans "Gestion des Activités"
3. Cliquer sur "Voir les participants"
4. Sélectionner une demande EN_ATTENTE
5. Cliquer sur "Accepter"
6. Vérifier la boîte email du client

### Test 3: Email Refus

1. Se connecter en tant que partenaire
2. Aller dans "Gestion des Activités"
3. Cliquer sur "Voir les participants"
4. Sélectionner une demande EN_ATTENTE
5. Cliquer sur "Refuser"
6. Vérifier la boîte email du client

---

## 🐛 Dépannage

### Problème: Email du partenaire NULL

**Symptôme**: Logs montrent `📧 Envoi de l'email au partenaire: null`

**Causes possibles**:
1. Le `user_id` dans `partenaire` est NULL
2. Le JOIN ne fonctionne pas
3. La méthode `getAllWithPartenaireInfo()` n'est pas utilisée

**Solution**:
```sql
-- Vérifier le user_id
SELECT id, user_id, nom_entreprise FROM partenaire;

-- Mettre à jour si nécessaire
UPDATE partenaire 
SET user_id = (SELECT id FROM users WHERE email = 'partenaire@example.com')
WHERE id = 1;
```

### Problème: Email non envoyé

**Symptôme**: Logs montrent `❌ Erreur d'authentification email`

**Causes possibles**:
1. Mot de passe d'application incorrect
2. Validation en 2 étapes non activée
3. Connexion internet coupée

**Solution**:
1. Régénérer un mot de passe d'application Gmail
2. Vérifier `email.properties`
3. Tester la connexion internet

### Problème: Email en spam

**Symptôme**: Email reçu mais dans les spams

**Solution**:
1. Marquer comme "Non spam"
2. Ajouter l'expéditeur aux contacts
3. Créer un filtre Gmail

---

## ✅ Checklist de Validation

- [ ] Configuration email dans `email.properties`
- [ ] Mot de passe d'application Gmail généré
- [ ] Tables de base de données créées
- [ ] `user_id` dans `partenaire` correctement renseigné
- [ ] Emails dans la table `users`
- [ ] JOIN fonctionne dans MySQL
- [ ] Email du partenaire récupéré (non NULL)
- [ ] Email envoyé au partenaire lors d'une nouvelle demande
- [ ] Email envoyé au client lors d'une acceptation
- [ ] Email envoyé au client lors d'un refus
- [ ] Emails reçus dans les boîtes respectives
- [ ] Design des emails correct (couleurs, contenu)

---

## 📊 Statistiques

### Emails Envoyés par Type

| Type | Déclencheur | Destinataire | Couleur |
|------|-------------|--------------|---------|
| Nouvelle Demande | Client envoie demande | Partenaire | Bleu |
| Acceptation | Partenaire accepte | Client | Vert |
| Refus | Partenaire refuse | Client | Rouge |

### Temps de Traitement

- Envoi d'email: ~2-5 secondes
- Thread séparé: Non bloquant pour l'interface
- Fallback texte: Si HTML échoue

---

## 🎯 Résultat Final

Le système de mailing entre client et partenaire est maintenant complet et fonctionnel:

1. ✅ Client envoie demande → Partenaire reçoit email
2. ✅ Partenaire accepte → Client reçoit email vert
3. ✅ Partenaire refuse → Client reçoit email rouge
4. ✅ Emails HTML avec design moderne
5. ✅ Fallback texte si HTML échoue
6. ✅ Logs détaillés pour debugging
7. ✅ Thread séparé (non bloquant)
8. ✅ Validation des emails avant envoi

Le système est prêt à être utilisé! 🎉
