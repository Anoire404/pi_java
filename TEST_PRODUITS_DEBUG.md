# Debug - Problème d'Affichage des Produits

## 🔍 Diagnostic

Le problème est que les produits ne s'affichent pas dans la page Gestion Produits après le redesign.

## 📋 Checklist de Vérification

### 1. Vérifier la Base de Données

```sql
-- Vérifier qu'il existe un partenaire avec ID=1
SELECT * FROM partenaire WHERE id = 1;

-- Vérifier qu'il existe des produits pour ce partenaire
SELECT * FROM produits WHERE partenaire_id = 1;

-- Si aucun résultat, créer des données de test
```

### 2. Créer des Données de Test

```sql
-- 1. Créer un utilisateur partenaire
INSERT INTO user (name, prenom, email, num, role) 
VALUES ('Boutique', 'Test', 'partenaire@test.com', 611111111, 'partenaire');

-- 2. Récupérer l'ID de l'utilisateur
SET @user_id = LAST_INSERT_ID();

-- 3. Créer le partenaire avec ID=1
INSERT INTO partenaire (id, user_id, nom_entreprise, responsable_nom, statut) 
VALUES (1, @user_id, 'Ma Boutique Test', 'Test Partenaire', 'actif')
ON DUPLICATE KEY UPDATE user_id = @user_id;

-- 4. Ajouter des produits de test
INSERT INTO produits (nom, description, prix, quantite, partenaire_id, statut) 
VALUES 
('Laptop Dell', 'Ordinateur portable 15 pouces', 899.99, 10, 1, 'actif'),
('Souris Logitech', 'Souris sans fil ergonomique', 29.99, 50, 1, 'actif'),
('Clavier Mécanique', 'Clavier gaming RGB', 79.99, 25, 1, 'actif'),
('iPhone 15', 'Smartphone Apple', 12999.00, 18, 1, 'actif');
```

### 3. Vérifier les Logs Console

Quand vous lancez l'application, vous devriez voir dans la console :

```
✅ Auto-connexion partenaire ID: 1 (user_id: X)
✅ GestionProduits - partenaireId reçu: 1
🔄 Chargement des produits pour partenaire ID: 1
✅ 4 produits chargés et affichés dans la table
  - Laptop Dell (Prix: 899.99, Stock: 10)
  - Souris Logitech (Prix: 29.99, Stock: 50)
  - Clavier Mécanique (Prix: 79.99, Stock: 25)
  - iPhone 15 (Prix: 12999.0, Stock: 18)
```

### 4. Messages d'Erreur Possibles

#### "⚠️ Aucun partenaire trouvé avec ID=1"
**Cause :** Pas de partenaire dans la base de données  
**Solution :** Exécuter le script SQL ci-dessus

#### "⚠️ partenaireId non défini"
**Cause :** `setPartenaireId()` n'a pas été appelé  
**Solution :** Vérifier que PartnerHomeController appelle bien cette méthode

#### "❌ Erreur SQL"
**Cause :** Problème de connexion ou requête SQL  
**Solution :** Vérifier la connexion à la base de données

## 🧪 Test Étape par Étape

### Étape 1 : Vérifier la Base de Données

```sql
-- Compter les partenaires
SELECT COUNT(*) as nb_partenaires FROM partenaire;

-- Compter les produits
SELECT COUNT(*) as nb_produits FROM produits;

-- Voir les produits du partenaire 1
SELECT p.*, pa.nom_entreprise 
FROM produits p
JOIN partenaire pa ON p.partenaire_id = pa.id
WHERE pa.id = 1;
```

### Étape 2 : Lancer l'Application

1. Ouvrir `mainfx.java`
2. Vérifier que le code charge `PartnerHome.fxml`
3. Lancer l'application
4. Observer la console

### Étape 3 : Cliquer sur "E-commerce"

1. Dans PartnerHome, cliquer sur "🛒 E-commerce"
2. Observer la console pour les messages
3. Vérifier si la table s'affiche

### Étape 4 : Si la Table est Vide

**Vérifier dans la console :**
- Y a-t-il le message "✅ GestionProduits - partenaireId reçu: 1" ?
- Y a-t-il le message "✅ X produits chargés" ?
- Y a-t-il des erreurs SQL ?

**Si partenaireId = -1 :**
- Le partenaire n'existe pas dans la base
- Exécuter le script SQL de création

**Si 0 produits chargés :**
- Aucun produit pour ce partenaire
- Ajouter des produits avec le script SQL

## 🔧 Solution Rapide

Si vous voulez tester rapidement, exécutez ce script complet :

```sql
-- Nettoyer les données existantes (optionnel)
DELETE FROM produits WHERE partenaire_id = 1;
DELETE FROM partenaire WHERE id = 1;
DELETE FROM user WHERE email = 'partenaire@test.com';

-- Créer l'environnement de test
INSERT INTO user (name, prenom, email, num, role) 
VALUES ('Boutique', 'Test', 'partenaire@test.com', 611111111, 'partenaire');

SET @user_id = LAST_INSERT_ID();

INSERT INTO partenaire (id, user_id, nom_entreprise, responsable_nom, statut) 
VALUES (1, @user_id, 'Ma Boutique Test', 'Test Partenaire', 'actif');

INSERT INTO produits (nom, description, prix, quantite, partenaire_id, categorie, statut) 
VALUES 
('Laptop Dell XPS', 'Ordinateur portable haute performance', 899.99, 10, 1, 'Informatique', 'actif'),
('Souris Logitech MX', 'Souris sans fil ergonomique', 29.99, 50, 1, 'Accessoires', 'actif'),
('Clavier Mécanique RGB', 'Clavier gaming avec rétroéclairage', 79.99, 25, 1, 'Accessoires', 'actif'),
('iPhone 15 Pro', 'Smartphone Apple dernière génération', 12999.00, 18, 1, 'Téléphones', 'actif'),
('iPad Air', 'Tablette Apple 10.9 pouces', 5999.00, 15, 1, 'Tablettes', 'actif');

-- Vérifier
SELECT 'PARTENAIRE' as type, COUNT(*) as count FROM partenaire WHERE id = 1
UNION ALL
SELECT 'PRODUITS', COUNT(*) FROM produits WHERE partenaire_id = 1;
```

Résultat attendu :
```
type        | count
------------|------
PARTENAIRE  | 1
PRODUITS    | 5
```

## 📱 Test Final

1. Exécuter le script SQL complet
2. Relancer l'application
3. Cliquer sur "E-commerce"
4. Les 5 produits devraient s'afficher

## 🐛 Si Ça Ne Fonctionne Toujours Pas

Envoyez-moi :
1. Les messages de la console
2. Le résultat de `SELECT * FROM partenaire WHERE id = 1;`
3. Le résultat de `SELECT * FROM produits WHERE partenaire_id = 1;`

Je pourrai alors identifier le problème exact !
