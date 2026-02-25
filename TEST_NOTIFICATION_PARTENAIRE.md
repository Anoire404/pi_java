# 🔍 Test des Notifications Partenaire

## Étape 1: Exécuter le diagnostic SQL

Copiez et exécutez ce script dans phpMyAdmin:

```sql
-- 1. Vérifier la table partenaire
SELECT '=== TABLE PARTENAIRE ===' as info;
SELECT id, nom_entreprise, user_id, email FROM partenaire;

-- 2. Vérifier les activités
SELECT '=== ACTIVITES ===' as info;
SELECT id, nom, partenaire_id FROM activite;

-- 3. Vérifier la correspondance
SELECT '=== CORRESPONDANCE ===' as info;
SELECT 
    a.id as activite_id,
    a.nom as activite_nom,
    a.partenaire_id,
    p.user_id as partenaire_user_id
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id;
```

## Étape 2: Recompiler le projet

```bash
mvn clean compile
```

## Étape 3: Lancer l'application

```bash
mvn javafx:run
```

## Étape 4: Tester

1. Se connecter en tant que CLIENT
2. Envoyer une demande de participation
3. Vérifier dans la console les logs:
   - `🔍 DEBUG: partenaireId = X`
   - `🔍 DEBUG: partenaire_id X → user_id Y`
   - `✅ Notification créée pour le partenaire #X (user_id: Y)`

## Étape 5: Vérifier la base de données

```sql
SELECT * FROM notification 
WHERE user_type='PARTENAIRE' 
ORDER BY date_creation DESC 
LIMIT 5;
```

## Étape 6: Se connecter en tant que PARTENAIRE

1. Déconnexion
2. Connexion avec le compte partenaire
3. Vérifier que le badge 🔔 apparaît
4. Cliquer sur le badge pour voir les notifications

---

## ⚠️ Si le problème persiste

Envoyez-moi les résultats de ces requêtes SQL:

```sql
-- Requête 1
SELECT id, nom_entreprise, user_id FROM partenaire;

-- Requête 2
SELECT id, nom, partenaire_id FROM activite;

-- Requête 3
SELECT user_id, user_type, type, titre FROM notification ORDER BY date_creation DESC LIMIT 5;
```
