# Système d'Emails Complet - Nexora

## 📧 Vue d'Ensemble

Le système d'emails de Nexora gère automatiquement toutes les notifications entre clients et partenaires.

## 🔄 Flux Complet des Emails

### 1️⃣ Client Demande Participation

**Déclencheur** : Client clique sur "Demander participation"

**Action** : Email envoyé au PARTENAIRE

**Contenu** :
```
┌─────────────────────────────────────────┐
│  🔔 Nouvelle demande de participation   │
├─────────────────────────────────────────┤
│  Bonjour [Nom Partenaire],              │
│                                         │
│  Vous avez reçu une nouvelle demande    │
│  de participation !                     │
│                                         │
│  👤 Informations du client              │
│  • Nom: [Nom Client]                    │
│  • Email: [Email Client]                │
│  • Téléphone: [Tel Client]              │
│                                         │
│  📋 Détails de l'activité               │
│  • Activité: [Nom]                      │
│  • Lieu: [Lieu]                         │
│  • Date: [Date]                         │
│                                         │
│  [ Voir les demandes ]                  │
└─────────────────────────────────────────┘
```

**Destinataire** : Email du partenaire (récupéré de la base)

---

### 2️⃣ Partenaire Accepte la Demande

**Déclencheur** : Partenaire clique sur "Accepter"

**Action** : Email envoyé au CLIENT

**Contenu** :
```
┌─────────────────────────────────────────┐
│  ✅ Demande Acceptée !          (VERT)  │
├─────────────────────────────────────────┤
│  Bonjour [Nom Client],                  │
│                                         │
│  Bonne nouvelle ! Votre demande a été   │
│  ACCEPTÉE.                              │
│                                         │
│  📋 Détails de l'activité               │
│  • Activité: [Nom]                      │
│  • Lieu: [Lieu]                         │
│  • Date: [Date]                         │
│  • Prix: [Prix] TND                     │
│                                         │
│  👤 Informations du partenaire          │
│  • Nom: [Nom Partenaire]                │
│  • Email: [Email]                       │
│  • Téléphone: [Tel]                     │
│                                         │
│  💳 Prochaines étapes                   │
│  1. Connectez-vous                      │
│  2. Allez dans 'Activités'              │
│  3. Cliquez sur 'Payer'                 │
│                                         │
│  ⚠️ Paiement dans les 48 heures         │
│                                         │
│  [ Accéder à mon compte ]               │
└─────────────────────────────────────────┘
```

**Destinataire** : Email du client

---

### 3️⃣ Partenaire Refuse la Demande

**Déclencheur** : Partenaire clique sur "Refuser"

**Action** : Email envoyé au CLIENT

**Contenu** :
```
┌─────────────────────────────────────────┐
│  ❌ Demande Refusée            (ROUGE)  │
├─────────────────────────────────────────┤
│  Bonjour [Nom Client],                  │
│                                         │
│  Nous sommes désolés, votre demande a   │
│  été REFUSÉE.                           │
│                                         │
│  📋 Détails de l'activité               │
│  • Activité: [Nom]                      │
│  • Lieu: [Lieu]                         │
│  • Date: [Date]                         │
│                                         │
│  👤 Informations du partenaire          │
│  • Nom: [Nom Partenaire]                │
│  • Email: [Email]                       │
│  • Téléphone: [Tel]                     │
│                                         │
│  ❓ Raisons possibles                   │
│  • Places complètes                     │
│  • Critères non remplis                 │
│  • Activité annulée                     │
│                                         │
│  💡 Que faire maintenant ?              │
│  • Consultez d'autres activités         │
│  • Contactez le partenaire              │
│                                         │
│  [ Voir d'autres activités ]            │
└─────────────────────────────────────────┘
```

**Destinataire** : Email du client

---

## 🎨 Design des Emails

### Couleurs par Type

| Type | Couleur | Icône | Bouton |
|------|---------|-------|--------|
| Nouvelle demande | Bleu (#3B82F6) | 🔔 | Bleu |
| Acceptation | Vert (#4CAF50) | ✅ | Vert |
| Refus | Rouge (#EF4444) | ❌ | Bleu |

### Format

- **HTML** : Design moderne avec couleurs et mise en page
- **Texte** : Fallback si HTML échoue
- **Responsive** : Compatible mobile et desktop

---

## 🔧 Configuration Technique

### Fichiers Impliqués

1. **EmailService.java**
   - `createNewDemandeEmailHtmlForPartenaire()` - Email au partenaire
   - `createAcceptanceEmailHtml()` - Email d'acceptation
   - `createRejectionEmailHtml()` - Email de refus
   - `sendHtmlEmail()` - Envoi HTML
   - `sendEmail()` - Envoi texte (fallback)

2. **ActivitesClientController.java**
   - `envoyerEmailNouvelleDemandeAuPartenaire()` - Notification partenaire

3. **ParticipantsController.java**
   - `envoyerEmailAcceptation()` - Notification acceptation
   - `envoyerEmailRefus()` - Notification refus

### Configuration Email

Fichier : `src/main/resources/email.properties`

```properties
mail.from=rahmabenali17@gmail.com
mail.password=daaxtdckehzwdegk
```

---

## ✅ Vérification du Système

### Test Complet

1. **Test Demande Participation**
   ```
   Client → Demande participation
   ↓
   Partenaire reçoit email 🔔
   ```

2. **Test Acceptation**
   ```
   Partenaire → Accepte demande
   ↓
   Client reçoit email ✅ (vert)
   ```

3. **Test Refus**
   ```
   Partenaire → Refuse demande
   ↓
   Client reçoit email ❌ (rouge)
   ```

### Logs à Vérifier

```
📧 Envoi de l'email au partenaire: partenaire@email.com
✅ Email envoyé au partenaire avec succès

📧 Envoi de l'email d'acceptation à: client@email.com
✅ Email HTML envoyé avec succès à: client@email.com

📧 Envoi de l'email de refus à: client@email.com
✅ Email HTML envoyé avec succès à: client@email.com
```

---

## 🚨 Résolution de Problèmes

### Email Non Reçu

**Problème** : Le partenaire ne reçoit pas l'email de nouvelle demande

**Solutions** :
1. Vérifier que l'email du partenaire est dans la base de données
2. Vérifier les logs : `📧 Envoi de l'email au partenaire: ...`
3. Vérifier le dossier spam
4. Vérifier la configuration `email.properties`

**Requête SQL** :
```sql
-- Vérifier l'email du partenaire
SELECT p.id, p.nom_entreprise, u.email 
FROM partenaire p 
JOIN users u ON p.user_id = u.id 
WHERE p.id = [ID_PARTENAIRE];
```

### Email du Partenaire NULL

**Problème** : `❌ Email du partenaire non disponible`

**Cause** : L'email n'est pas récupéré de la base

**Solution** : Vérifier la requête SQL dans `ActiviteService.getByPartenaire()`

```java
// La requête doit inclure le JOIN avec users
SELECT a.*, 
       p.nom_entreprise as partenaire_nom,
       u.email as partenaire_email,
       p.responsable_telephone as partenaire_telephone
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id
LEFT JOIN users u ON p.user_id = u.id
WHERE a.partenaire_id = ?
```

---

## 📊 Statistiques

### Emails Envoyés par Action

| Action | Destinataire | Type | Couleur |
|--------|--------------|------|---------|
| Demande participation | Partenaire | Notification | Bleu |
| Acceptation | Client | Confirmation | Vert |
| Refus | Client | Information | Rouge |

### Taux de Succès

- ✅ Email HTML : Prioritaire
- 📧 Email Texte : Fallback automatique
- ⚠️ Validation : Email non null/vide

---

## 🎯 Résumé

Le système d'emails de Nexora est **complet et automatique** :

1. ✅ Client demande → Partenaire notifié
2. ✅ Partenaire accepte → Client notifié (vert)
3. ✅ Partenaire refuse → Client notifié (rouge)
4. ✅ Design moderne et professionnel
5. ✅ Validation et gestion d'erreurs
6. ✅ Fallback texte si HTML échoue

**Tout fonctionne automatiquement !** 🚀
