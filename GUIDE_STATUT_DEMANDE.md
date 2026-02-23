# 📊 Guide - Suivi du Statut des Demandes de Participation

## ✨ Nouvelle Fonctionnalité

Le client peut maintenant voir en temps réel le statut de sa demande de participation pour chaque activité.

## 🎯 Fonctionnement

### 1. Affichage Automatique du Statut

Quand le client clique sur une activité, le système vérifie automatiquement s'il a déjà envoyé une demande et affiche le statut sur le bouton "Participer":

- **"Envoyer Demande"** → Aucune demande envoyée
- **"⏳ En attente"** → Demande envoyée, en attente de validation
- **"✅ Acceptée"** → Demande acceptée, peut payer
- **"✅ Payé"** → Paiement effectué, participation confirmée
- **"❌ Refusée - Réessayer"** → Demande refusée, peut réessayer

### 2. Bouton "Voir Statut"

Le client peut cliquer sur le bouton "Voir Statut" pour obtenir des informations détaillées:

#### Statut: EN_ATTENTE ⏳
```
⏳ DEMANDE EN ATTENTE

Votre demande de participation a été envoyée avec succès.

📋 Détails:
• Activité: [Nom de l'activité]
• Date demande: [Date]
• Statut: En attente de validation

Le partenaire [Nom] va examiner votre demande.
Vous serez notifié dès qu'une décision sera prise.
```

#### Statut: ACCEPTEE ✅ (Non payé)
```
✅ DEMANDE ACCEPTÉE

Bonne nouvelle! Le partenaire a accepté votre demande.

📋 Détails:
• Activité: [Nom de l'activité]
• Date demande: [Date]
• Statut: Acceptée
• Paiement: En attente

💳 Vous pouvez maintenant procéder au paiement 
en cliquant sur le bouton 'Payer'.
```

#### Statut: ACCEPTEE ✅ (Payé)
```
✅ DEMANDE ACCEPTÉE - PAIEMENT EFFECTUÉ

Félicitations! Votre participation est confirmée.

📋 Détails:
• Activité: [Nom de l'activité]
• Date demande: [Date]
• Statut: Acceptée et payée
• Paiement: Effectué ✓

Vous recevrez un email de confirmation avec tous les détails.
```

#### Statut: REFUSEE ❌
```
❌ DEMANDE REFUSÉE

Malheureusement, votre demande a été refusée.

📋 Détails:
• Activité: [Nom de l'activité]
• Date demande: [Date]
• Statut: Refusée

Raisons possibles:
• Places complètes
• Critères non remplis
• Activité annulée

Vous pouvez contacter le partenaire pour plus d'informations:
📧 [Email du partenaire]
📞 [Téléphone du partenaire]
```

## 🔄 Flux Complet

### Pour le CLIENT:

1. **Sélectionner une activité**
   - Cliquer sur une activité dans la liste
   - Le système vérifie automatiquement le statut

2. **Envoyer une demande**
   - Remplir les informations (nom, email, téléphone)
   - Cliquer "Envoyer Demande"
   - Le bouton devient "⏳ En attente"
   - Bouton "Payer" désactivé

3. **Vérifier le statut**
   - Cliquer "Voir Statut" à tout moment
   - Voir les détails complets de la demande
   - Connaître les prochaines étapes

4. **Attendre la décision du partenaire**
   - Le partenaire examine la demande
   - Accepte ou refuse

5. **Si accepté**
   - Le bouton devient "✅ Acceptée"
   - Bouton "Payer" activé
   - Cliquer "Payer" pour ouvrir l'interface de paiement

6. **Après paiement**
   - Le bouton devient "✅ Payé"
   - Participation confirmée
   - Email de confirmation envoyé

7. **Si refusé**
   - Le bouton devient "❌ Refusée - Réessayer"
   - Possibilité de contacter le partenaire
   - Possibilité d'envoyer une nouvelle demande

### Pour le PARTENAIRE:

1. **Voir les demandes**
   - Aller dans "Gestion Activités"
   - Cliquer "Voir Participants" sur une activité

2. **Examiner les demandes**
   - Voir les informations du client
   - Nom, email, téléphone
   - Date de la demande

3. **Prendre une décision**
   - Cliquer "Accepter" ou "Refuser"
   - Le client est notifié automatiquement

## 🎨 Interface Utilisateur

### Boutons d'action:
```
[Envoyer Demande]  [Voir Statut]  [Payer]
```

### États des boutons:

| Statut Demande | Bouton Participer | Bouton Payer | Bouton Voir Statut |
|----------------|-------------------|--------------|-------------------|
| Aucune demande | ✅ Actif | ❌ Désactivé | ✅ Actif |
| EN_ATTENTE | ❌ "⏳ En attente" | ❌ Désactivé | ✅ Actif |
| ACCEPTEE (non payé) | ❌ "✅ Acceptée" | ✅ Actif | ✅ Actif |
| ACCEPTEE (payé) | ❌ "✅ Payé" | ❌ Désactivé | ✅ Actif |
| REFUSEE | ✅ "❌ Réessayer" | ❌ Désactivé | ✅ Actif |

## 🧪 Test du Système

### Test 1: Envoyer une demande
```
1. Se connecter comme client
2. Aller dans "Activités"
3. Sélectionner une activité
4. Vérifier: bouton = "Envoyer Demande"
5. Remplir les informations
6. Cliquer "Envoyer Demande"
7. Vérifier: bouton = "⏳ En attente"
8. Cliquer "Voir Statut"
9. Vérifier: message "DEMANDE EN ATTENTE"
```

### Test 2: Acceptation par le partenaire
```
1. Se connecter comme partenaire
2. Aller dans "Gestion Activités"
3. Cliquer "Voir Participants"
4. Sélectionner la demande
5. Cliquer "Accepter"
6. Se reconnecter comme client
7. Sélectionner l'activité
8. Vérifier: bouton = "✅ Acceptée"
9. Vérifier: bouton "Payer" activé
10. Cliquer "Voir Statut"
11. Vérifier: message "DEMANDE ACCEPTÉE"
```

### Test 3: Paiement
```
1. Cliquer "Payer"
2. Interface de paiement s'ouvre
3. Entrer les détails de carte
4. Confirmer le paiement
5. Vérifier: bouton = "✅ Payé"
6. Cliquer "Voir Statut"
7. Vérifier: message "PAIEMENT EFFECTUÉ"
```

### Test 4: Refus par le partenaire
```
1. Se connecter comme partenaire
2. Refuser une demande
3. Se reconnecter comme client
4. Sélectionner l'activité
5. Vérifier: bouton = "❌ Refusée - Réessayer"
6. Cliquer "Voir Statut"
7. Vérifier: message "DEMANDE REFUSÉE"
8. Voir les coordonnées du partenaire
```

## 💡 Avantages

✅ **Transparence totale** - Le client sait toujours où en est sa demande
✅ **Moins de questions** - Toutes les informations sont affichées clairement
✅ **Meilleure UX** - Interface intuitive avec emojis et couleurs
✅ **Communication facilitée** - Coordonnées du partenaire disponibles
✅ **Automatisation** - Vérification automatique du statut
✅ **Feedback immédiat** - Le client voit les changements en temps réel

## 🔧 Fichiers Modifiés

- `src/main/java/controller/ActivitesClientController.java`
  - Ajout de `voirStatutDemande()`
  - Ajout de `checkDemandeStatus()`
  - Modification de `showDetails()`

- `src/main/resources/ActivitesClient.fxml`
  - Ajout du bouton "Voir Statut"

## 📞 Support

Si vous avez des questions ou des problèmes:
1. Vérifier les logs console
2. Vérifier que la base de données est à jour
3. Tester avec différents comptes (client et partenaire)
