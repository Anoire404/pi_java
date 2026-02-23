# Test Auto-Remplissage avec Différents Clients

## Objectif
Vérifier que les informations du client connecté sont automatiquement remplies dans le formulaire de participation, et que le message de bienvenue change selon le client.

## Pré-requis

### 1. Créer les clients de test
Exécuter le script SQL:
```sql
source CREER_CLIENTS_TEST.sql
```

Cela créera 5 clients de test:
1. Kd Neila - kd.neila@email.com
2. Ahmed Ben Ali - ahmed.benali@email.com
3. Fatma Trabelsi - fatma.trabelsi@email.com
4. Mohamed Gharbi - mohamed.gharbi@email.com
5. Salma Jebali - salma.jebali@email.com

Mot de passe pour tous: `password123`

## Tests à Effectuer

### Test 1: Client Kd Neila

**Étapes:**
1. Se connecter avec:
   - Email: `kd.neila@email.com`
   - Mot de passe: `password123`

2. Vérifier le message de bienvenue:
   - Dashboard: "Bienvenue, Kd Neila"
   - Page Activités: "Bienvenue, Kd Neila"

3. Cliquer sur "Activités" dans le menu

4. Sélectionner une activité

5. Vérifier les informations pré-remplies:
   - **Votre nom**: `Kd Neila` (lecture seule, fond gris)
   - **Email**: `kd.neila@email.com` (lecture seule, fond gris)
   - **Téléphone**: `12345678` (lecture seule, fond gris)
   - **Méthode de paiement**: Modifiable ✏️

6. Vérifier les informations du partenaire:
   - Nom du partenaire affiché
   - Email du partenaire affiché
   - Téléphone du partenaire affiché

**Résultat attendu:**
✅ Toutes les informations de Kd Neila sont pré-remplies
✅ Les champs sont en lecture seule (non modifiables)
✅ Seule la méthode de paiement est modifiable

---

### Test 2: Client Ahmed Ben Ali

**Étapes:**
1. Se déconnecter
2. Se connecter avec:
   - Email: `ahmed.benali@email.com`
   - Mot de passe: `password123`

3. Vérifier le message de bienvenue:
   - Dashboard: "Bienvenue, Ahmed Ben Ali"
   - Page Activités: "Bienvenue, Ahmed Ben Ali"

4. Cliquer sur "Activités"

5. Sélectionner une activité

6. Vérifier les informations pré-remplies:
   - **Votre nom**: `Ahmed Ben Ali` (lecture seule)
   - **Email**: `ahmed.benali@email.com` (lecture seule)
   - **Téléphone**: `98765432` (lecture seule)

**Résultat attendu:**
✅ Les informations ont changé pour Ahmed Ben Ali
✅ Plus aucune trace de Kd Neila
✅ Le système s'adapte au client connecté

---

### Test 3: Client Fatma Trabelsi

**Étapes:**
1. Se déconnecter
2. Se connecter avec:
   - Email: `fatma.trabelsi@email.com`
   - Mot de passe: `password123`

3. Vérifier le message de bienvenue:
   - "Bienvenue, Fatma Trabelsi"

4. Vérifier les informations pré-remplies:
   - **Votre nom**: `Fatma Trabelsi`
   - **Email**: `fatma.trabelsi@email.com`
   - **Téléphone**: `55123456`

**Résultat attendu:**
✅ Les informations de Fatma sont affichées
✅ Le système fonctionne pour tous les clients

---

### Test 4: Envoi de Demande avec Différents Clients

**Objectif:** Vérifier que chaque client peut envoyer sa propre demande

**Étapes:**

#### Client 1: Kd Neila
1. Se connecter en tant que Kd Neila
2. Sélectionner l'activité "ranim - Zaghouan"
3. Choisir "Carte Bancaire"
4. Cliquer "Envoyer Demande"
5. Vérifier que la demande est créée avec les infos de Kd Neila

#### Client 2: Ahmed Ben Ali
1. Se déconnecter et se connecter en tant que Ahmed
2. Sélectionner la même activité "ranim - Zaghouan"
3. Choisir "Espèces"
4. Cliquer "Envoyer Demande"
5. Vérifier que la demande est créée avec les infos d'Ahmed

#### Vérification en Base de Données
```sql
SELECT 
    pd.id,
    pd.activite_id,
    pd.client_id,
    pd.nom_client,
    pd.email_client,
    pd.telephone_client,
    pd.statut,
    a.nom as activite_nom
FROM participation_demande pd
JOIN activite a ON pd.activite_id = a.id
ORDER BY pd.date_demande DESC
LIMIT 10;
```

**Résultat attendu:**
✅ Deux demandes distinctes pour la même activité
✅ Une avec les infos de Kd Neila
✅ Une avec les infos d'Ahmed Ben Ali

---

### Test 5: Changement de Client en Cours de Session

**Objectif:** Vérifier que le système gère correctement le changement de client

**Étapes:**
1. Se connecter en tant que Kd Neila
2. Aller sur "Activités"
3. Sélectionner une activité
4. Noter les informations pré-remplies
5. Se déconnecter
6. Se connecter en tant que Mohamed Gharbi
7. Aller sur "Activités"
8. Sélectionner la même activité
9. Vérifier que les informations ont changé

**Résultat attendu:**
✅ Les informations de Kd Neila ne sont plus visibles
✅ Les informations de Mohamed sont affichées
✅ Pas de mélange entre les deux clients

---

## Vérifications Techniques

### 1. SessionManager
Vérifier que `SessionManager.getCurrentUser()` retourne le bon utilisateur:

```java
user currentUser = SessionManager.getCurrentUser();
System.out.println("Client connecté: " + currentUser.getPrenom() + " " + currentUser.getName());
System.out.println("Email: " + currentUser.getEmail());
System.out.println("Téléphone: " + currentUser.getNum());
```

### 2. Base de Données
Vérifier les demandes par client:

```sql
-- Demandes de Kd Neila
SELECT * FROM participation_demande 
WHERE email_client = 'kd.neila@email.com';

-- Demandes d'Ahmed Ben Ali
SELECT * FROM participation_demande 
WHERE email_client = 'ahmed.benali@email.com';
```

### 3. Logs Console
Vérifier dans la console:
- Aucune erreur de NullPointerException
- Les informations du bon client sont chargées
- Les requêtes SQL s'exécutent correctement

---

## Problèmes Possibles et Solutions

### Problème 1: Message de bienvenue ne change pas

**Symptôme:** Le message reste "Bienvenue, Kd Neila" même après connexion d'un autre client

**Cause:** Session non mise à jour

**Solution:**
1. Vérifier que `SessionManager.setCurrentUser()` est appelé au login
2. Vérifier que `afficherBienvenue()` est appelé dans `initialize()`
3. Redémarrer l'application

### Problème 2: Informations pré-remplies incorrectes

**Symptôme:** Les champs montrent les infos d'un autre client

**Cause:** Session non effacée à la déconnexion

**Solution:**
1. Ajouter `SessionManager.clearSession()` à la déconnexion
2. Vérifier que `remplirInfosClient()` utilise bien `SessionManager.getCurrentUser()`

### Problème 3: Champs vides

**Symptôme:** Les champs ne sont pas pré-remplis

**Cause:** `SessionManager.getCurrentUser()` retourne null

**Solution:**
1. Vérifier que l'utilisateur est bien connecté
2. Vérifier que `setUser()` est appelé dans DashboardClientController
3. Vérifier les logs pour voir si une erreur est levée

### Problème 4: Téléphone affiché comme "0"

**Symptôme:** Le téléphone s'affiche "0" au lieu du numéro

**Cause:** Le champ `num` dans la base est 0 ou NULL

**Solution:**
```sql
UPDATE user 
SET num = 12345678 
WHERE email = 'kd.neila@email.com';
```

---

## Checklist de Validation

### Interface Utilisateur
- [ ] Message de bienvenue affiché dans Dashboard
- [ ] Message de bienvenue affiché dans page Activités
- [ ] Message change selon le client connecté
- [ ] Champs nom, email, téléphone pré-remplis
- [ ] Champs en lecture seule (fond gris)
- [ ] Méthode de paiement modifiable
- [ ] Informations partenaire affichées

### Fonctionnalités
- [ ] Envoi de demande avec infos correctes
- [ ] Chaque client peut envoyer sa propre demande
- [ ] Pas de mélange entre les clients
- [ ] Déconnexion efface la session
- [ ] Reconnexion charge le bon client

### Base de Données
- [ ] Demandes enregistrées avec bon client_id
- [ ] Demandes enregistrées avec bon email
- [ ] Demandes enregistrées avec bon téléphone
- [ ] Pas de doublons

---

## Résultat Final Attendu

Après tous les tests, le système doit:

1. ✅ Afficher le bon message de bienvenue pour chaque client
2. ✅ Pré-remplir automatiquement les informations du client connecté
3. ✅ Empêcher la modification des informations pré-remplies
4. ✅ Permettre uniquement le choix de la méthode de paiement
5. ✅ Créer des demandes avec les bonnes informations
6. ✅ Gérer correctement le changement de client
7. ✅ Afficher les informations du partenaire depuis la base de données

---

## Support

Si un test échoue:
1. Consulter la section "Problèmes Possibles et Solutions"
2. Vérifier les logs de la console
3. Exécuter les requêtes SQL de vérification
4. Consulter `GUIDE_AUTO_REMPLISSAGE.md`
