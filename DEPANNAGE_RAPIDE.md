# 🔧 Dépannage Rapide - Erreur XML Résolue

## ✅ Problème Résolu

**Erreur**: `ParseError at [row,col]:[39,84] - Le nom de l'identité doit immédiatement suivre le caractère "&"`

**Solution**: Changé "Avis & Commentaires" en "Avis et Commentaires" dans `DashboardClient.fxml` ligne 39

## 🧪 Test de Connexion Client

### Étape 1: Compiler le projet
```bash
mvn clean compile
```

### Étape 2: Lancer l'application
```bash
mvn javafx:run
```

### Étape 3: Se connecter avec un compte client
- Email: `client@test.com`
- Mot de passe: `client123`

### Étape 4: Vérifier les modules
Le dashboard client devrait afficher 5 modules:

**SHOPPING**
- 🛍️ Catalogue Produits
- 📋 Mes Commandes

**DÉCOUVRIR**
- 🎯 Activités
- 🌍 Destinations
- ⭐ Avis et Commentaires

## 🎯 Flux de Réservation d'Activité

### Pour le CLIENT:
1. Cliquer sur "🎯 Activités"
2. Voir toutes les activités avec infos partenaire
3. Cliquer "Participer" → Demande envoyée (statut: EN_ATTENTE)
4. Bouton "Payer" désactivé jusqu'à acceptation
5. Attendre que le partenaire accepte
6. Une fois accepté → Bouton "Payer" activé
7. Cliquer "Payer" → Interface de paiement s'ouvre
8. Entrer les détails de carte
9. Confirmer le paiement

### Pour le PARTENAIRE:
1. Se connecter avec compte partenaire
2. Cliquer sur "Gestion Activités"
3. Voir uniquement SES activités
4. Cliquer "Voir Participants" sur une activité
5. Voir les demandes de participation
6. Accepter ou refuser les demandes
7. Le client reçoit la notification

## 📋 Vérifications Importantes

### Si le client ne peut pas se connecter:
```sql
-- Vérifier que l'utilisateur existe
SELECT * FROM users WHERE role='Client';

-- Créer un utilisateur client si nécessaire
INSERT INTO users (nom, prenom, email, num, role, mdp) 
VALUES ('Test', 'Client', 'client@test.com', 12345678, 'Client', 'client123');
```

### Si les activités ne s'affichent pas:
```sql
-- Vérifier les activités
SELECT a.*, p.nom as partenaire_nom 
FROM activite a 
LEFT JOIN partenaire p ON a.partenaire_id = p.id;
```

### Si la séparation partenaire ne fonctionne pas:
- Vérifier les logs console pour voir l'ID partenaire
- Vérifier que `SessionManager.setCurrentPartenaireId()` est appelé
- Vérifier que chaque activité a un `partenaire_id` valide

## 🐛 Logs de Débogage

Les logs suivants devraient apparaître dans la console:

```
✅ Utilisateur trouvé dans la base
✅ Objet user créé - ID: X
🔄 Chargement du FXML: /DashboardClient.fxml
✅ FXML chargé, récupération du contrôleur...
✅ Contrôleur récupéré, appel de setUser()...
✅ setUser() appelé, changement de scène...
✅ Connexion réussie !
```

## 📞 Support

Si le problème persiste:
1. Vérifier les logs console complets
2. Vérifier que tous les fichiers FXML existent
3. Vérifier la structure de la base de données
4. Nettoyer et recompiler: `mvn clean compile`
