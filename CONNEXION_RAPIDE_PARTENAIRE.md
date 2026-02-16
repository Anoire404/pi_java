# Connexion Rapide Partenaire - Guide

## ✅ Solution Implémentée

Le système se connecte maintenant **automatiquement** avec le premier partenaire de la base de données (ID = 1) quand vous ouvrez `PartnerHome.fxml`.

## 🔧 Comment ça fonctionne ?

1. Vous lancez l'application avec `mainfx.java` (configuré pour charger `PartnerHome.fxml`)
2. Le `PartnerHomeController` détecte qu'aucun utilisateur n'est connecté
3. Il cherche automatiquement le partenaire avec `id = 1` dans la table `partenaire`
4. Il crée une session avec ce partenaire
5. Vous pouvez maintenant cliquer sur "E-commerce" et accéder à la gestion des produits

## 📊 Prérequis Base de Données

### 1. Créer un utilisateur partenaire

```sql
INSERT INTO user (name, prenom, email, num, role) 
VALUES ('Dupont', 'Jean', 'jean.dupont@entreprise.com', 612345678, 'partenaire');
```

### 2. Récupérer l'ID de l'utilisateur créé

```sql
SELECT id FROM user WHERE email = 'jean.dupont@entreprise.com';
-- Supposons que l'ID retourné est 5
```

### 3. Créer le partenaire associé

```sql
INSERT INTO partenaire (id, user_id, nom_entreprise, responsable_nom, statut) 
VALUES (1, 5, 'Entreprise Test', 'Jean Dupont', 'actif');
```

**Important :** Le `id` du partenaire doit être `1` pour l'auto-connexion, et `user_id` doit correspondre à l'ID de l'utilisateur créé à l'étape 1.

## 🧪 Test Rapide

### Étape 1 : Vérifier vos données

```sql
-- Vérifier que le partenaire existe
SELECT * FROM partenaire WHERE id = 1;

-- Vérifier l'utilisateur associé
SELECT u.*, p.* 
FROM user u 
JOIN partenaire p ON u.id = p.user_id 
WHERE p.id = 1;
```

### Étape 2 : Lancer l'application

1. Ouvrez `mainfx.java`
2. Vérifiez que le code charge `PartnerHome.fxml` (déjà configuré)
3. Lancez l'application
4. Vérifiez la console : vous devriez voir `✅ Auto-connexion partenaire ID: 1`

### Étape 3 : Tester E-commerce

1. Cliquez sur le bouton "🛒 E-commerce"
2. La page "Gestion Produits" s'ouvre
3. Vous pouvez ajouter/modifier/supprimer des produits

## 🔄 Changer de Partenaire

Si vous voulez tester avec un autre partenaire, modifiez cette ligne dans `PartnerHomeController.java` :

```java
// Ligne 28
Partenaire partenaire = partenaireService.getById(1);  // ← Changez 1 par l'ID voulu
```

Ou créez plusieurs partenaires et changez l'ID selon vos besoins.

## 🐛 Dépannage

### Erreur "Aucun utilisateur connecté"

**Cause :** Aucun partenaire avec `id = 1` dans la base de données

**Solution :**
```sql
-- Vérifier si le partenaire existe
SELECT * FROM partenaire WHERE id = 1;

-- Si vide, créer un partenaire (voir section Prérequis)
```

### Erreur "Aucun partenaire trouvé pour cet utilisateur"

**Cause :** Le `user_id` dans la table `partenaire` ne correspond pas à un utilisateur existant

**Solution :**
```sql
-- Vérifier la cohérence
SELECT p.id, p.user_id, u.id as user_exists
FROM partenaire p
LEFT JOIN user u ON p.user_id = u.id
WHERE p.id = 1;

-- Si user_exists est NULL, corriger le user_id
UPDATE partenaire SET user_id = [ID_VALIDE] WHERE id = 1;
```

## 📝 Structure Complète de Test

```sql
-- Script complet pour créer un environnement de test

-- 1. Créer l'utilisateur
INSERT INTO user (name, prenom, email, num, role) 
VALUES ('Test', 'Partenaire', 'partenaire@test.com', 600000000, 'partenaire');

-- 2. Récupérer l'ID (remplacez @user_id par l'ID réel après exécution)
SET @user_id = LAST_INSERT_ID();

-- 3. Créer le partenaire
INSERT INTO partenaire (id, user_id, nom_entreprise, responsable_nom, statut) 
VALUES (1, @user_id, 'Entreprise Test', 'Partenaire Test', 'actif');

-- 4. Vérifier
SELECT u.id as user_id, u.name, u.role, p.id as partenaire_id, p.nom_entreprise
FROM user u
JOIN partenaire p ON u.id = p.user_id
WHERE p.id = 1;
```

## ✨ Avantages de cette Solution

- ✅ Pas besoin de système de login complexe pour tester
- ✅ Connexion automatique au démarrage
- ✅ Facile à changer de partenaire (modifier l'ID)
- ✅ Parfait pour le développement et les tests
- ✅ Peut être remplacé par un vrai système de login plus tard

## 🔐 Pour la Production

Pour une application en production, vous devriez :
1. Créer une vraie page de login avec email/mot de passe
2. Vérifier les credentials dans la base de données
3. Initialiser la session après authentification réussie
4. Supprimer l'auto-connexion du `PartnerHomeController`
