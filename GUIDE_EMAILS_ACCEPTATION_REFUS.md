# Guide des Emails d'Acceptation et de Refus

## 🎨 Design des Emails

Les emails d'acceptation et de refus ont maintenant le même design moderne, avec des couleurs différentes selon le statut.

### ✅ Email d'Acceptation (Vert)

**Couleur principale** : Vert (#4CAF50)

**Contenu** :
- ✅ En-tête vert avec "Demande Acceptée !"
- 📋 Détails de l'activité (nom, lieu, date, prix)
- 👤 Informations du partenaire (nom, email, téléphone)
- 💳 Prochaines étapes pour le paiement
- ⚠️ Rappel : Paiement dans les 48 heures
- Bouton vert "Accéder à mon compte"

### ❌ Email de Refus (Rouge)

**Couleur principale** : Rouge (#EF4444)

**Contenu** :
- ❌ En-tête rouge avec "Demande Refusée"
- 📋 Détails de l'activité (nom, lieu, date)
- 👤 Informations du partenaire (nom, email, téléphone)
- ❓ Raisons possibles du refus
  - Places complètes
  - Critères non remplis
  - Activité annulée
  - Autres contraintes
- 💡 Suggestions : Voir d'autres activités
- Bouton bleu "Voir d'autres activités"

## 📧 Aperçu Visuel

### Email d'Acceptation
```
┌─────────────────────────────────────────┐
│  ✅ Demande Acceptée !                  │ ← Vert
├─────────────────────────────────────────┤
│  Bonjour Sara,                          │
│                                         │
│  Bonne nouvelle ! Votre demande a été   │
│  ACCEPTÉE.                              │
│                                         │
│  📋 Détails de l'activité               │
│  • Activité: Amine                      │
│  • Lieu: Tunis                          │
│  • Date: 2024-03-15                     │
│  • Prix: 50.00 TND                      │
│                                         │
│  👤 Informations du partenaire          │
│  • Nom: Entreprise de moohamed          │
│  • Email: contact@entreprise.com        │
│  • Téléphone: +216 XX XXX XXX           │
│                                         │
│  💳 Prochaines étapes                   │
│  1. Connectez-vous                      │
│  2. Allez dans 'Activités'              │
│  3. Cliquez sur 'Payer'                 │
│                                         │
│  ⚠️ Paiement dans les 48 heures         │
│                                         │
│  [ Accéder à mon compte ]  ← Bouton vert│
└─────────────────────────────────────────┘
```

### Email de Refus
```
┌─────────────────────────────────────────┐
│  ❌ Demande Refusée                     │ ← Rouge
├─────────────────────────────────────────┤
│  Bonjour Sara,                          │
│                                         │
│  Nous sommes désolés, votre demande a   │
│  été REFUSÉE.                           │
│                                         │
│  📋 Détails de l'activité               │
│  • Activité: Amine                      │
│  • Lieu: Tunis                          │
│  • Date: 2024-03-15                     │
│                                         │
│  👤 Informations du partenaire          │
│  • Nom: Entreprise de moohamed          │
│  • Email: contact@entreprise.com        │
│  • Téléphone: +216 XX XXX XXX           │
│                                         │
│  ❓ Raisons possibles                   │
│  • Places complètes                     │
│  • Critères non remplis                 │
│  • Activité annulée                     │
│                                         │
│  💡 Que faire maintenant ?              │
│  • Consultez d'autres activités         │
│  • Contactez le partenaire              │
│  • Restez à l'affût                     │
│                                         │
│  [ Voir d'autres activités ] ← Bouton bleu│
└─────────────────────────────────────────┘
```

## 🔧 Fonctionnement Technique

### Méthodes Créées

1. **EmailService.java**
   - `createAcceptanceEmailHtml()` - Email HTML d'acceptation (vert)
   - `createRejectionEmailHtml()` - Email HTML de refus (rouge)
   - `createRejectionEmailBody()` - Email texte de refus (fallback)

2. **ParticipantsController.java**
   - `envoyerEmailAcceptation()` - Envoie l'email d'acceptation
   - `envoyerEmailRefus()` - Envoie l'email de refus

### Logique d'Envoi

```java
// 1. Essayer d'envoyer en HTML
boolean sent = EmailService.sendHtmlEmail(email, subject, htmlBody);

// 2. Si échec, envoyer en texte simple
if (!sent) {
    EmailService.sendEmail(email, subject, textBody);
}
```

## 🎯 Utilisation

### Accepter une Demande

1. Partenaire se connecte
2. Va dans "Gestion Activités"
3. Clique sur "Participants"
4. Sélectionne une demande
5. Clique sur "Accepter"
6. ✅ Email vert envoyé automatiquement

### Refuser une Demande

1. Partenaire se connecte
2. Va dans "Gestion Activités"
3. Clique sur "Participants"
4. Sélectionne une demande
5. Clique sur "Refuser"
6. ❌ Email rouge envoyé automatiquement

## 📱 Compatibilité

Les emails sont compatibles avec :
- ✅ Gmail
- ✅ Outlook
- ✅ Yahoo Mail
- ✅ Apple Mail
- ✅ Clients mobiles (iOS, Android)

## 🎨 Personnalisation

Pour modifier les couleurs ou le contenu :

1. Ouvrez `src/main/java/com/pi/utils/EmailService.java`
2. Modifiez les méthodes :
   - `createAcceptanceEmailHtml()` pour l'acceptation
   - `createRejectionEmailHtml()` pour le refus

### Couleurs Utilisées

**Acceptation** :
- Principal : `#4CAF50` (Vert)
- Secondaire : `#2196F3` (Bleu)
- Alerte : `#FF9800` (Orange)

**Refus** :
- Principal : `#EF4444` (Rouge)
- Secondaire : `#3B82F6` (Bleu)
- Info : `#FF9800` (Orange)

## ✅ Avantages

1. **Design cohérent** - Même structure pour acceptation et refus
2. **Couleurs distinctes** - Vert = accepté, Rouge = refusé
3. **Informations complètes** - Tous les détails nécessaires
4. **Responsive** - S'adapte aux mobiles
5. **Professionnel** - Look moderne et soigné
6. **Fallback** - Version texte si HTML échoue

## 🚀 Test

Pour tester les emails :

```bash
mvn clean compile
mvn javafx:run
```

1. Connectez-vous en tant que partenaire
2. Acceptez ou refusez une demande
3. Vérifiez l'email reçu par le client

## 📝 Notes

- Les emails sont envoyés en arrière-plan (thread séparé)
- Validation de l'email avant envoi
- Gestion des erreurs avec messages clairs
- Logs détaillés pour le débogage
