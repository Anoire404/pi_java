# Connexion Rapide Client - Guide

## ✅ Solution Implémentée

Le système se connecte maintenant **automatiquement** avec le premier client de la base de données (ID = 1) quand vous ouvrez `UserHome.fxml`.

## 🔧 Comment ça fonctionne ?

1. Vous lancez l'application avec `mainfx.java` (configuré pour charger `UserHome.fxml`)
2. Le `UserHomeController` détecte qu'aucun utilisateur n'est connecté
3. Il cherche automatiquement le client avec `id = 1` dans la table `client`
4. Il crée une session avec ce client
5. Vous pouvez maintenant cliquer sur "Catalogue" et voir tous les produits

## 📊 Prérequis Base de Données

### 1. Créer un utilisateur client

```sql
INSERT INTO user (name, prenom, email, num, role) 
VALUES ('Martin', 'Sophie', 'sophie.martin@email.com', 612345678, 'client');
```

### 2. Récupérer l'ID de l'utilisateur créé

```sql
SELECT id FROM user WHERE email = 'sophie.martin@email.com';
-- Supposons que l'ID retourné est 10
```

### 3. Créer le client associé

```sql
INSERT INTO client (id, user_id, nom, prenom, email, telephone, adresse) 
VALUES (1, 10, 'Martin', 'Sophie', 'sophie.martin@email.com', '0612345678', '123 Rue Test');
```

**Important :** Le `id` du client doit être `1` pour l'auto-connexion, et `user_id` doit correspondre à l'ID de l'utilisateur créé à l'étape 1.

## 🧪 Test Rapide

### Étape 1 : Vérifier vos données

```sql
-- Vérifier que le client existe
SELECT * FROM client WHERE id = 1;

-- Vérifier l'utilisateur associé
SELECT u.*, c.* 
FROM user u 
JOIN client c ON u.id = c.user_id 
WHERE c.id = 1;
```

### Étape 2 : Lancer l'application

1. Ouvrez `mainfx.java`
2. Vérifiez que le code charge `UserHome.fxml` (déjà configuré par défaut)
3. Lancez l'application
4. Vérifiez la console : vous devriez voir `✅ Auto-connexion client ID: 1`

### Étape 3 : Tester le Catalogue

1. Cliquez sur le bouton "🧾 Catalogue"
2. La page "Catalogue Client" s'ouvre
3. TOUS les produits ajoutés par les partenaires s'affichent
4. Vous pouvez ajouter des produits au panier

## 🔄 Basculer entre Client et Partenaire

### Pour tester en mode CLIENT (par défaut) :

Dans `mainfx.java`, laissez le code actif :
```java
FXMLLoader loader = new FXMLLoader(getClass().getResource("/UserHome.fxml"));
Parent root = loader.load();
stage.setTitle("NEX-ORA - Espace Utilisateur");
```

### Pour tester en mode PARTENAIRE :

Dans `mainfx.java`, commentez le code client et décommentez le code partenaire :
```java
// MODE 1 : TEST PARTENAIRE
FXMLLoader loader = new FXMLLoader(getClass().getResource("/PartnerHome.fxml"));
Parent root = loader.load();
stage.setTitle("NEX-ORA - Espace Partenaire");

// MODE 2 : TEST CLIENT (Commentez ces lignes)
/*
FXMLLoader loader = new FXMLLoader(getClass().getResource("/UserHome.fxml"));
Parent root = loader.load();
stage.setTitle("NEX-ORA - Espace Utilisateur");
*/
```

## 🔄 Changer de Client

Si vous voulez tester avec un autre client, modifiez cette ligne dans `UserHomeController.java` :

```java
// Ligne 30
Client client = clientService.getById(1);  // ← Changez 1 par l'ID voulu
```

## 🐛 Dépannage

### Erreur "Aucun utilisateur connecté"

**Cause :** Aucun client avec `id = 1` dans la base de données

**Solution :**
```sql
-- Vérifier si le client existe
SELECT * FROM client WHERE id = 1;

-- Si vide, créer un client (voir section Prérequis)
```

### Erreur "Client non identifié" dans le catalogue

**Cause :** Le `user_id` dans la table `client` ne correspond pas à un utilisateur existant

**Solution :**
```sql
-- Vérifier la cohérence
SELECT c.id, c.user_id, u.id as user_exists
FROM client c
LEFT JOIN user u ON c.user_id = u.id
WHERE c.id = 1;

-- Si user_exists est NULL, corriger le user_id
UPDATE client SET user_id = [ID_VALIDE] WHERE id = 1;
```

### Le catalogue est vide

**Cause :** Aucun produit dans la table `produits`

**Solution :**
```sql
-- Vérifier les produits
SELECT * FROM produits;

-- Si vide, ajouter des produits de test (voir CONNEXION_RAPIDE_PARTENAIRE.md)
```

## 📝 Structure Complète de Test

```sql
-- Script complet pour créer un environnement de test CLIENT

-- 1. Créer l'utilisateur
INSERT INTO user (name, prenom, email, num, role) 
VALUES ('Test', 'Client', 'client@test.com', 600000000, 'client');

-- 2. Récupérer l'ID
SET @user_id = LAST_INSERT_ID();

-- 3. Créer le client
INSERT INTO client (id, user_id, nom, prenom, email, telephone, adresse) 
VALUES (1, @user_id, 'Test', 'Client', 'client@test.com', '0600000000', 'Adresse Test');

-- 4. Vérifier
SELECT u.id as user_id, u.name, u.role, c.id as client_id, c.nom, c.prenom
FROM user u
JOIN client c ON u.id = c.user_id
WHERE c.id = 1;
```

## 📝 Environnement Complet (Client + Partenaire + Produits)

```sql
-- ========================================
-- 1. CRÉER UN PARTENAIRE
-- ========================================
INSERT INTO user (name, prenom, email, num, role) 
VALUES ('Entreprise', 'Partenaire', 'partenaire@test.com', 611111111, 'partenaire');

SET @partenaire_user_id = LAST_INSERT_ID();

INSERT INTO partenaire (id, user_id, nom_entreprise, responsable_nom, statut) 
VALUES (1, @partenaire_user_id, 'Boutique Test', 'Partenaire Test', 'actif');

-- ========================================
-- 2. CRÉER UN CLIENT
-- ========================================
INSERT INTO user (name, prenom, email, num, role) 
VALUES ('Martin', 'Sophie', 'client@test.com', 622222222, 'client');

SET @client_user_id = LAST_INSERT_ID();

INSERT INTO client (id, user_id, nom, prenom, email, telephone, adresse) 
VALUES (1, @client_user_id, 'Martin', 'Sophie', 'client@test.com', '0622222222', '123 Rue Test');

-- ========================================
-- 3. AJOUTER DES PRODUITS
-- ========================================
INSERT INTO produits (nom, description, prix, quantite, partenaire_id, categorie, statut) 
VALUES 
('Laptop Dell', 'Ordinateur portable 15 pouces', 899.99, 10, 1, 'Informatique', 'actif'),
('Souris Logitech', 'Souris sans fil ergonomique', 29.99, 50, 1, 'Accessoires', 'actif'),
('Clavier Mécanique', 'Clavier gaming RGB', 79.99, 0, 1, 'Accessoires', 'actif'),
('Écran 24"', 'Moniteur Full HD', 199.99, 15, 1, 'Informatique', 'actif');

-- ========================================
-- 4. VÉRIFIER TOUT
-- ========================================
SELECT 'PARTENAIRE' as type, p.id, p.nom_entreprise, u.email 
FROM partenaire p 
JOIN user u ON p.user_id = u.id
UNION ALL
SELECT 'CLIENT' as type, c.id, CONCAT(c.nom, ' ', c.prenom), u.email 
FROM client c 
JOIN user u ON c.user_id = u.id;

SELECT COUNT(*) as nb_produits FROM produits;
```

## ✨ Avantages de cette Solution

- ✅ Pas besoin de système de login pour tester
- ✅ Connexion automatique au démarrage
- ✅ Facile à basculer entre Client et Partenaire
- ✅ Parfait pour le développement et les tests
- ✅ Peut être remplacé par un vrai système de login plus tard

## 🎯 Workflow de Test Complet

1. **Créer les données** (utilisez le script SQL ci-dessus)
2. **Tester le Partenaire** :
   - Modifier `mainfx.java` pour charger `PartnerHome.fxml`
   - Lancer l'app → Cliquer "E-commerce" → Ajouter des produits
3. **Tester le Client** :
   - Modifier `mainfx.java` pour charger `UserHome.fxml`
   - Lancer l'app → Cliquer "Catalogue" → Voir tous les produits
   - Ajouter au panier

## 🔐 Pour la Production

Pour une application en production, vous devriez :
1. Créer une vraie page de login avec email/mot de passe
2. Vérifier les credentials dans la base de données
3. Initialiser la session après authentification réussie
4. Supprimer l'auto-connexion des contrôleurs
