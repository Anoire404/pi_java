# 🚀 Guide de Démarrage Rapide - NEX-ORA

## ✅ Ce qui a été implémenté

Vous pouvez maintenant tester votre application **sans système de login** grâce à l'auto-connexion :

- ✅ **Mode Partenaire** : Connexion automatique avec `partenaire_id = 1`
- ✅ **Mode Client** : Connexion automatique avec `client_id = 1`
- ✅ **Catalogue** : Affiche TOUS les produits de tous les partenaires
- ✅ **Gestion Produits** : Le partenaire peut ajouter/modifier/supprimer ses produits

## 🎯 Démarrage en 3 Étapes

### Étape 1 : Préparer la Base de Données

Exécutez ce script SQL pour créer un environnement de test complet :

```sql
-- 1. CRÉER UN PARTENAIRE
INSERT INTO user (name, prenom, email, num, role) 
VALUES ('Entreprise', 'Partenaire', 'partenaire@test.com', 611111111, 'partenaire');

SET @partenaire_user_id = LAST_INSERT_ID();

INSERT INTO partenaire (id, user_id, nom_entreprise, responsable_nom, statut) 
VALUES (1, @partenaire_user_id, 'Boutique Test', 'Partenaire Test', 'actif');

-- 2. CRÉER UN CLIENT
INSERT INTO user (name, prenom, email, num, role) 
VALUES ('Martin', 'Sophie', 'client@test.com', 622222222, 'client');

SET @client_user_id = LAST_INSERT_ID();

INSERT INTO client (id, user_id, nom, prenom, email, telephone, adresse) 
VALUES (1, @client_user_id, 'Martin', 'Sophie', 'client@test.com', '0622222222', '123 Rue Test');

-- 3. AJOUTER DES PRODUITS DE TEST
INSERT INTO produits (nom, description, prix, quantite, partenaire_id, categorie, statut) 
VALUES 
('Laptop Dell', 'Ordinateur portable 15 pouces', 899.99, 10, 1, 'Informatique', 'actif'),
('Souris Logitech', 'Souris sans fil', 29.99, 50, 1, 'Accessoires', 'actif'),
('Clavier Mécanique', 'Clavier gaming RGB', 79.99, 0, 1, 'Accessoires', 'actif');
```

### Étape 2 : Choisir le Mode de Test

Ouvrez `src/main/java/com/pi/mainfx.java` :

**Pour tester en MODE CLIENT (par défaut) :**
```java
// Laissez ce code actif
FXMLLoader loader = new FXMLLoader(getClass().getResource("/UserHome.fxml"));
Parent root = loader.load();
stage.setTitle("NEX-ORA - Espace Utilisateur");
```

**Pour tester en MODE PARTENAIRE :**
```java
// Décommentez ces lignes
FXMLLoader loader = new FXMLLoader(getClass().getResource("/PartnerHome.fxml"));
Parent root = loader.load();
stage.setTitle("NEX-ORA - Espace Partenaire");

// Et commentez le code client
/*
FXMLLoader loader = new FXMLLoader(getClass().getResource("/UserHome.fxml"));
...
*/
```

### Étape 3 : Lancer et Tester

1. **Lancez l'application** (Run `mainfx.java`)
2. **Vérifiez la console** : vous devriez voir `✅ Auto-connexion...`
3. **Testez les fonctionnalités** :

#### En Mode Partenaire :
- Cliquez sur "🛒 E-commerce"
- Ajoutez/modifiez/supprimez des produits
- Les produits sont liés à votre `partenaire_id`

#### En Mode Client :
- Cliquez sur "🧾 Catalogue"
- Voyez TOUS les produits de tous les partenaires
- Ajoutez des produits au panier

## 📊 Structure des Tables Requises

```sql
-- Table user
CREATE TABLE user (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    prenom VARCHAR(100),
    email VARCHAR(100),
    num INT,
    role VARCHAR(50)
);

-- Table partenaire
CREATE TABLE partenaire (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    nom_entreprise VARCHAR(200),
    responsable_nom VARCHAR(100),
    statut VARCHAR(50),
    FOREIGN KEY (user_id) REFERENCES user(id)
);

-- Table client
CREATE TABLE client (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    nom VARCHAR(100),
    prenom VARCHAR(100),
    email VARCHAR(100),
    telephone VARCHAR(20),
    adresse VARCHAR(255),
    date_inscription TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id)
);

-- Table produits
CREATE TABLE produits (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(200),
    description TEXT,
    prix DOUBLE,
    quantite INT,
    partenaire_id INT,
    categorie VARCHAR(100),
    statut VARCHAR(50),
    FOREIGN KEY (partenaire_id) REFERENCES partenaire(id)
);
```

## 🔍 Vérification Rapide

```sql
-- Vérifier que tout est en place
SELECT 'PARTENAIRE' as type, COUNT(*) as count FROM partenaire WHERE id = 1
UNION ALL
SELECT 'CLIENT', COUNT(*) FROM client WHERE id = 1
UNION ALL
SELECT 'PRODUITS', COUNT(*) FROM produits;
```

Résultat attendu :
```
type        | count
------------|------
PARTENAIRE  | 1
CLIENT      | 1
PRODUITS    | 3 (ou plus)
```

## 🐛 Problèmes Courants

### "Aucun utilisateur connecté"
→ Vérifiez que `partenaire.id = 1` ou `client.id = 1` existe dans la base

### "Aucun partenaire/client trouvé"
→ Vérifiez que `user_id` dans partenaire/client correspond à un user existant

### Le catalogue est vide
→ Vérifiez que la table `produits` contient des données

### Erreur de connexion base de données
→ Vérifiez `mydatabase.java` et vos paramètres de connexion

## 📚 Guides Détaillés

- **CONNEXION_RAPIDE_PARTENAIRE.md** - Guide complet pour le mode partenaire
- **CONNEXION_RAPIDE_CLIENT.md** - Guide complet pour le mode client
- **GUIDE_TEST_ECOMMERCE.md** - Tests et validation du système

## 🎓 Prochaines Étapes

Une fois que tout fonctionne :

1. **Ajouter un vrai système de login** avec email/mot de passe
2. **Sécuriser les mots de passe** (hashing)
3. **Gérer les sessions** de manière plus robuste
4. **Ajouter la gestion du panier** et des commandes
5. **Implémenter les paiements**

## 💡 Astuce

Pour basculer rapidement entre les modes, créez deux configurations de lancement dans votre IDE :
- **Run Configuration 1** : Mode Client (UserHome.fxml)
- **Run Configuration 2** : Mode Partenaire (PartnerHome.fxml)

Bon développement ! 🚀
