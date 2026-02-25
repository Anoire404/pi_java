# 🔧 Dépannage: Partenaire ne reçoit pas de notifications

## 🐛 Problème

Le partenaire ne reçoit pas de notifications quand un client envoie une demande de participation.

---

## 🔍 Diagnostic

### Étape 1: Vérifier les logs de la console

Quand un client envoie une demande, vous devriez voir dans la console:
```
🔍 DEBUG: partenaireId = X pour l'activité: [nom]
✅ Notification créée pour le partenaire #X
```

**Si vous voyez:**
```
🔍 DEBUG: partenaireId = 0 pour l'activité: [nom]
❌ ERREUR: partenaireId est 0 ou invalide!
```

→ Le problème est confirmé: `partenaireId` est 0 ou NULL.

---

### Étape 2: Vérifier la base de données

Exécutez ce script SQL:

```sql
-- Vérifier les activités
SELECT id, nom, partenaire_id FROM activite;
```

**Résultat attendu:**
```
id | nom                  | partenaire_id
---+----------------------+--------------
1  | Go Trip - Zaghouan   | 1
2  | Amine - Zaghouan     | 1
```

**Si partenaire_id est NULL ou 0:**
```
id | nom                  | partenaire_id
---+----------------------+--------------
1  | Go Trip - Zaghouan   | NULL    ❌
2  | Amine - Zaghouan     | 0       ❌
```

→ C'est le problème!

---

## ✅ Solution

### Solution 1: Corriger toutes les activités (UN SEUL partenaire)

Si vous avez un seul partenaire dans votre système:

```sql
-- Vérifier l'ID du partenaire
SELECT id, nom_entreprise FROM partenaire;

-- Mettre à jour toutes les activités
UPDATE activite 
SET partenaire_id = 1 
WHERE partenaire_id IS NULL OR partenaire_id = 0;

-- Vérifier
SELECT id, nom, partenaire_id FROM activite;
```

### Solution 2: Corriger activité par activité (PLUSIEURS partenaires)

Si vous avez plusieurs partenaires:

```sql
-- Lister les partenaires
SELECT id, nom_entreprise FROM partenaire;

-- Associer chaque activité à son partenaire
UPDATE activite SET partenaire_id = 1 WHERE id = 1;
UPDATE activite SET partenaire_id = 2 WHERE id = 2;
-- etc.
```

### Solution 3: Script automatique

Utilisez le script `DIAGNOSTIC_PARTENAIRE_ID.sql`:

```bash
mysql -u root -p java < DIAGNOSTIC_PARTENAIRE_ID.sql
```

---

## 🧪 Test après correction

### Test 1: Vérifier la base de données

```sql
SELECT 
    a.id,
    a.nom,
    a.partenaire_id,
    p.nom_entreprise
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id;
```

**Résultat attendu:**
```
id | nom                | partenaire_id | nom_entreprise
---+--------------------+---------------+----------------
1  | Go Trip - Zaghouan | 1             | Mon Entreprise
2  | Amine - Zaghouan   | 1             | Mon Entreprise
```

### Test 2: Envoyer une demande

1. Recompiler le projet:
```bash
mvn clean compile
mvn javafx:run
```

2. Se connecter en tant que CLIENT

3. Envoyer une demande de participation

4. Vérifier dans la console:
```
🔍 DEBUG: partenaireId = 1 pour l'activité: Go Trip - Zaghouan
✅ Notification créée pour le partenaire #1
```

5. Vérifier dans la base de données:
```sql
SELECT * FROM notification WHERE user_type='PARTENAIRE' ORDER BY date_creation DESC LIMIT 1;
```

**Résultat attendu:**
```
id | user_id | user_type  | type            | titre
---+---------+------------+-----------------+---------------------------
1  | 1       | PARTENAIRE | NOUVELLE_DEMANDE| 🔔 Nouvelle demande...
```

### Test 3: Vérifier l'interface partenaire

1. Se connecter en tant que PARTENAIRE

2. Vérifier que le badge 🔔 apparaît avec le nombre de notifications

3. Cliquer sur le badge

4. Vérifier que la notification s'affiche

---

## 🔍 Diagnostic Avancé

### Vérifier la structure complète

```sql
-- 1. Vérifier les partenaires
SELECT 
    p.id as partenaire_id,
    p.nom_entreprise,
    p.user_id,
    u.email as partenaire_email
FROM partenaire p
LEFT JOIN users u ON p.user_id = u.id;

-- 2. Vérifier les activités
SELECT 
    a.id as activite_id,
    a.nom as activite_nom,
    a.partenaire_id,
    p.nom_entreprise,
    u.email as partenaire_email
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id
LEFT JOIN users u ON p.user_id = u.id;

-- 3. Vérifier les notifications
SELECT 
    n.id,
    n.user_id,
    n.user_type,
    n.type,
    n.titre,
    n.lue,
    u.email as destinataire
FROM notification n
LEFT JOIN users u ON n.user_id = u.id
WHERE n.user_type = 'PARTENAIRE'
ORDER BY n.date_creation DESC;
```

---

## 📊 Cas Typiques

### Cas 1: partenaire_id = NULL

**Cause:** Les activités ont été créées avant l'ajout du champ `partenaire_id`

**Solution:**
```sql
UPDATE activite SET partenaire_id = 1 WHERE partenaire_id IS NULL;
```

### Cas 2: partenaire_id = 0

**Cause:** Le formulaire de création d'activité n'enregistre pas le `partenaire_id`

**Solution:**
```sql
UPDATE activite SET partenaire_id = 1 WHERE partenaire_id = 0;
```

### Cas 3: partenaire_id incorrect

**Cause:** L'activité est associée à un partenaire qui n'existe pas

**Solution:**
```sql
-- Trouver les activités avec partenaire_id invalide
SELECT a.* 
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id
WHERE p.id IS NULL AND a.partenaire_id IS NOT NULL;

-- Corriger
UPDATE activite SET partenaire_id = 1 WHERE partenaire_id NOT IN (SELECT id FROM partenaire);
```

---

## 🔄 Prévention Future

### Modifier le formulaire de création d'activité

Pour éviter ce problème à l'avenir, assurez-vous que le `partenaire_id` est toujours enregistré lors de la création d'une activité.

Dans `GestionActivitesPartenaireController.java`:

```java
@FXML
private void ajouterActivite() {
    // ... validation ...
    
    // Récupérer l'ID du partenaire connecté
    user currentUser = SessionManager.getCurrentUser();
    int partenaireId = getPartenaireIdFromUser(currentUser.getId());
    
    Activite activite = new Activite(
        nom, type, lieu, date, images, prix, places,
        partenaireId  // ✅ Toujours passer le partenaireId
    );
    
    activiteService.ajouter(activite);
}

private int getPartenaireIdFromUser(int userId) {
    // Récupérer l'ID du partenaire depuis la table partenaire
    // SELECT id FROM partenaire WHERE user_id = ?
    return 1; // À implémenter
}
```

---

## ✅ Checklist de Vérification

### Base de Données
- [ ] Table `activite` a la colonne `partenaire_id`
- [ ] Toutes les activités ont un `partenaire_id` valide (> 0)
- [ ] Les `partenaire_id` correspondent à des partenaires existants
- [ ] Table `notification` existe et est accessible

### Code
- [ ] Log de débogage affiche le `partenaireId`
- [ ] Vérification `if (partenaireId > 0)` en place
- [ ] `NotificationManager.creerNotificationNouvelleDemande()` est appelé
- [ ] Pas d'erreur SQL dans la console

### Interface
- [ ] Badge 🔔 visible pour le partenaire
- [ ] Clic sur le badge ouvre la fenêtre
- [ ] Notifications affichées correctement

---

## 📞 Support

Si le problème persiste après avoir suivi ce guide:

1. **Vérifier les logs:**
   - Console Java
   - Logs MySQL

2. **Exécuter le diagnostic complet:**
   ```bash
   mysql -u root -p java < DIAGNOSTIC_PARTENAIRE_ID.sql
   ```

3. **Vérifier manuellement:**
   ```sql
   -- Créer une notification de test
   INSERT INTO notification (user_id, user_type, type, titre, message, activite_id)
   VALUES (1, 'PARTENAIRE', 'TEST', 'Test notification', 'Ceci est un test', 1);
   
   -- Vérifier qu'elle apparaît
   SELECT * FROM notification WHERE user_type='PARTENAIRE';
   ```

4. **Recompiler complètement:**
   ```bash
   mvn clean
   mvn compile
   mvn javafx:run
   ```

---

## ✨ Résumé

Le problème vient du fait que `partenaire_id` est NULL ou 0 dans la table `activite`.

**Solution rapide:**
```sql
UPDATE activite SET partenaire_id = 1 WHERE partenaire_id IS NULL OR partenaire_id = 0;
```

Puis recompiler et tester!
