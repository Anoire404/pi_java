# Guide: Affichage Automatique des Informations Partenaire

## Problème

Les informations du partenaire s'affichent comme "Non disponible" au lieu des vraies données:

```
Informations du Partenaire
📍 Partenaire: Non disponible
✉️ Email: Non disponible
📞 Téléphone: Non disponible
```

## Cause

Le problème vient de la base de données, pas du code. Trois causes possibles:

### Cause 1: Activité sans partenaire_id
```sql
SELECT * FROM activite WHERE partenaire_id IS NULL OR partenaire_id = 0;
```

### Cause 2: partenaire_id invalide
```sql
SELECT a.* 
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id
WHERE a.partenaire_id > 0 AND p.id IS NULL;
```

### Cause 3: Partenaire sans user_id
```sql
SELECT * FROM partenaire WHERE user_id IS NULL OR user_id = 0;
```

### Cause 4: user_id invalide
```sql
SELECT p.* 
FROM partenaire p
LEFT JOIN user u ON p.user_id = u.id
WHERE p.user_id > 0 AND u.id IS NULL;
```

## Solution Rapide

### Méthode 1: Script Automatique

Exécuter le script `SOLUTION_RAPIDE_PARTENAIRE.sql`:

```bash
mysql -u root -p nom_base < SOLUTION_RAPIDE_PARTENAIRE.sql
```

Ce script va:
1. ✅ Créer un utilisateur partenaire si nécessaire
2. ✅ Créer un partenaire associé
3. ✅ Associer toutes les activités à ce partenaire
4. ✅ Corriger les partenaires sans user_id

### Méthode 2: Diagnostic puis Correction

**Étape 1: Diagnostic**
```bash
mysql -u root -p nom_base < CORRIGER_INFOS_PARTENAIRE_ACTIVITES.sql
```

**Étape 2: Analyser les résultats**
- Regarder la section "PROBLÈMES DÉTECTÉS"
- Identifier les activités/partenaires problématiques

**Étape 3: Correction manuelle**
Voir les exemples ci-dessous selon le problème détecté

## Solutions Détaillées

### Solution 1: Créer un Utilisateur Partenaire

```sql
-- Créer l'utilisateur
INSERT INTO user (nom, prenom, email, num, role, mdp)
VALUES ('Travel', 'Rayen', 'rayen@travel.com', 98765432, 'partenaire', 'password123');

-- Vérifier
SELECT * FROM user WHERE email = 'rayen@travel.com';
```

### Solution 2: Créer un Partenaire

```sql
-- Récupérer l'ID de l'utilisateur
SET @user_id = (SELECT id FROM user WHERE email = 'rayen@travel.com');

-- Créer le partenaire
INSERT INTO partenaire (user_id, nom_entreprise, responsable_nom, responsable_telephone, statut)
VALUES (@user_id, 'Rayen Travel Agency', 'Rayen Travel', '98765432', 'actif');

-- Vérifier
SELECT * FROM partenaire WHERE user_id = @user_id;
```

### Solution 3: Associer les Activités au Partenaire

```sql
-- Récupérer l'ID du partenaire
SET @partenaire_id = (SELECT id FROM partenaire WHERE user_id = @user_id);

-- Associer toutes les activités
UPDATE activite 
SET partenaire_id = @partenaire_id
WHERE partenaire_id IS NULL OR partenaire_id = 0;

-- Vérifier
SELECT * FROM activite WHERE partenaire_id = @partenaire_id;
```

### Solution 4: Corriger un Partenaire Existant

```sql
-- Si le partenaire existe mais n'a pas de user_id
UPDATE partenaire 
SET user_id = (SELECT id FROM user WHERE email = 'rayen@travel.com')
WHERE id = 1;  -- Remplacer 1 par l'ID du partenaire
```

## Vérification

### Test 1: Vérifier la Chaîne Complète

```sql
SELECT 
    a.id as activite_id,
    a.nom as activite_nom,
    a.partenaire_id,
    p.id as partenaire_id_valide,
    p.user_id,
    u.id as user_id_valide,
    u.nom as user_nom,
    u.email as user_email,
    u.num as user_telephone
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id
LEFT JOIN user u ON p.user_id = u.id
WHERE a.date_activite >= CURDATE();
```

**Résultat attendu:**
- Toutes les colonnes doivent avoir des valeurs (pas de NULL)
- `partenaire_id_valide` = `partenaire_id`
- `user_id_valide` = `user_id`

### Test 2: Tester la Requête de l'Application

```sql
SELECT 
    a.nom as activite,
    COALESCE(u.nom, p.nom_entreprise, 'Non disponible') as partenaire_nom,
    COALESCE(u.email, 'Non disponible') as partenaire_email,
    COALESCE(CAST(u.num AS CHAR), p.responsable_telephone, 'Non disponible') as partenaire_telephone
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id
LEFT JOIN user u ON p.user_id = u.id
WHERE a.date_activite >= CURDATE();
```

**Résultat attendu:**
- Aucun "Non disponible"
- Toutes les informations affichées

### Test 3: Tester dans l'Application

1. Lancer l'application
2. Se connecter en tant que client
3. Aller sur "Activités"
4. Sélectionner une activité
5. Vérifier la section "Informations du Partenaire"

**Résultat attendu:**
```
Informations du Partenaire
📍 Partenaire: Rayen Travel
✉️ Email: rayen@travel.com
📞 Téléphone: 98765432
```

## Comprendre le Système

### Architecture des Données

```
activite
├── partenaire_id → partenaire
                    ├── user_id → user
                                  ├── nom
                                  ├── prenom
                                  ├── email
                                  └── num (téléphone)
```

### Requête SQL Utilisée

```sql
SELECT a.*, 
    COALESCE(u.nom, p.nom_entreprise, 'Non disponible') as partenaire_nom,
    COALESCE(u.email, 'Non disponible') as partenaire_email,
    COALESCE(CAST(u.num AS CHAR), p.responsable_telephone, 'Non disponible') as partenaire_telephone
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id
LEFT JOIN user u ON p.user_id = u.id
```

**Explication:**
- `COALESCE()` retourne la première valeur non-NULL
- Priorité: `user.nom` > `partenaire.nom_entreprise` > `'Non disponible'`
- Si `user` existe, on utilise ses données
- Sinon, on utilise les données du `partenaire`
- Sinon, on affiche "Non disponible"

### Flux de Données

```
1. Client sélectionne une activité
   ↓
2. ActiviteService.getAllWithPartenaireInfo()
   ↓
3. Requête SQL avec JOIN (activite → partenaire → user)
   ↓
4. Résultat mappé dans Activite.java
   ├── partenaireNom
   ├── partenaireEmail
   └── partenaireTelephone
   ↓
5. Affichage dans l'interface
   ├── partenaireNomLabel
   ├── partenaireEmailLabel
   └── partenaireTelLabel
```

## Cas d'Usage

### Cas 1: Nouvelle Installation

**Problème:** Base de données vide, aucune donnée

**Solution:**
1. Exécuter `SOLUTION_RAPIDE_PARTENAIRE.sql`
2. Créer des activités de test
3. Vérifier l'affichage

### Cas 2: Migration de Données

**Problème:** Anciennes activités sans partenaire

**Solution:**
1. Créer un partenaire par défaut
2. Associer toutes les anciennes activités
3. Corriger manuellement si nécessaire

### Cas 3: Plusieurs Partenaires

**Problème:** Chaque activité doit avoir son propre partenaire

**Solution:**
1. Créer un utilisateur pour chaque partenaire
2. Créer un partenaire pour chaque utilisateur
3. Associer chaque activité au bon partenaire

**Exemple:**
```sql
-- Partenaire 1: Rayen Travel
INSERT INTO user VALUES (NULL, 'Travel', 'rayen@travel.com', 'Rayen', 98765432, 'partenaire', 'pass');
INSERT INTO partenaire VALUES (NULL, LAST_INSERT_ID(), 'Rayen Travel', ...);

-- Partenaire 2: Adventure Tours
INSERT INTO user VALUES (NULL, 'Tours', 'contact@adventure.com', 'Adventure', 55123456, 'partenaire', 'pass');
INSERT INTO partenaire VALUES (NULL, LAST_INSERT_ID(), 'Adventure Tours', ...);

-- Associer les activités
UPDATE activite SET partenaire_id = 1 WHERE nom LIKE '%ranim%';
UPDATE activite SET partenaire_id = 2 WHERE nom LIKE '%adventure%';
```

## Maintenance

### Vérification Régulière

Exécuter périodiquement:
```sql
-- Vérifier les activités sans partenaire
SELECT COUNT(*) FROM activite 
WHERE (partenaire_id IS NULL OR partenaire_id = 0)
AND date_activite >= CURDATE();

-- Vérifier les partenaires sans user
SELECT COUNT(*) FROM partenaire 
WHERE user_id IS NULL OR user_id = 0;
```

### Prévention

Lors de la création d'une activité:
1. ✅ Toujours spécifier un `partenaire_id` valide
2. ✅ Vérifier que le partenaire existe
3. ✅ Vérifier que le partenaire a un `user_id` valide

## Dépannage

### Problème: Toujours "Non disponible" après correction

**Vérifications:**
1. Relancer l'application (fermer et rouvrir)
2. Vérifier que la base de données est bien mise à jour
3. Vérifier les logs de la console
4. Tester la requête SQL directement

### Problème: Certaines activités OK, d'autres non

**Cause:** Données incohérentes

**Solution:**
```sql
-- Identifier les activités problématiques
SELECT a.id, a.nom,
    CASE 
        WHEN p.id IS NULL THEN 'Pas de partenaire'
        WHEN u.id IS NULL THEN 'Partenaire sans user'
        ELSE 'OK'
    END as probleme
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id
LEFT JOIN user u ON p.user_id = u.id
WHERE a.date_activite >= CURDATE();

-- Corriger individuellement
UPDATE activite SET partenaire_id = [ID_VALIDE] WHERE id = [ID_ACTIVITE];
```

## Résumé

✅ **Le code fonctionne correctement**
❌ **Le problème vient des données manquantes**

**Solution en 3 étapes:**
1. Exécuter `SOLUTION_RAPIDE_PARTENAIRE.sql`
2. Vérifier avec `CORRIGER_INFOS_PARTENAIRE_ACTIVITES.sql`
3. Tester dans l'application

**Résultat attendu:**
Les informations du partenaire s'affichent automatiquement pour chaque activité!
