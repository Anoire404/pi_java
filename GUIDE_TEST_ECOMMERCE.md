# Guide de Test - Système E-commerce

## ✅ Problèmes Résolus

### 1. Affichage du Catalogue Client
- **Avant** : Le catalogue filtrait les produits (stock > 0, statut = "actif")
- **Maintenant** : TOUS les produits de la table `produits` s'affichent dans le catalogue client
- Les produits en rupture de stock affichent "Rupture de stock" en rouge mais restent visibles

### 2. Accès Partenaire à la Gestion des Produits
- **Avant** : Le partenaire ne pouvait pas accéder à son interface car le `partenaire_id` n'était pas transmis
- **Maintenant** : Le système récupère automatiquement le `partenaire_id` à partir du `user_id`

## 🔧 Modifications Effectuées

### Fichiers Créés
1. **SessionManager.java** - Gère la session utilisateur globale

### Fichiers Modifiés
1. **CatalogueClientController.java** - Suppression des filtres de stock et statut
2. **PartnerHomeController.java** - Récupération automatique du partenaire_id
3. **UserHomeController.java** - Transmission de l'utilisateur au catalogue
4. **DashboardClientController.java** - Initialisation de la session
5. **DashboardPartenaireController.java** - Initialisation de la session

## 🧪 Comment Tester

### Test 1 : Partenaire ajoute un produit

1. **Démarrer l'application en mode Partenaire**
   - Dans `mainfx.java`, décommenter le code pour DashboardPartenaire
   - Commenter le code pour DashboardClient

2. **Vérifier la base de données**
   - Assurez-vous qu'il existe un enregistrement dans la table `partenaire` avec :
     - `user_id = 1` (correspond au testUser)
     - Un `id` (partenaire_id)

3. **Lancer l'application**
   - Le dashboard partenaire s'affiche
   - Cliquer sur "E-commerce"
   - La page "Gestion Produits" s'ouvre avec le bon partenaire_id

4. **Ajouter un produit**
   - Cliquer sur "Ajouter"
   - Remplir les champs (nom, description, prix, quantité, statut)
   - Cliquer sur "Enregistrer"
   - Le produit est ajouté dans la table `produits` avec le `partenaire_id` correct

### Test 2 : Client voit tous les produits

1. **Démarrer l'application en mode Client**
   - Dans `mainfx.java`, utiliser le code pour DashboardClient (déjà actif)

2. **Vérifier la base de données**
   - Assurez-vous qu'il existe un enregistrement dans la table `client` avec :
     - `user_id = 2` (correspond au testUser client)

3. **Lancer l'application**
   - Le dashboard client s'affiche avec le catalogue
   - TOUS les produits de la table `produits` sont affichés
   - Les produits avec quantité = 0 affichent "Rupture de stock"
   - Les produits avec quantité > 0 ont un bouton "Ajouter au panier"

### Test 3 : Navigation depuis PartnerHome.fxml

1. **Modifier mainfx.java pour charger PartnerHome**
   ```java
   FXMLLoader loader = new FXMLLoader(getClass().getResource("/PartnerHome.fxml"));
   Parent root = loader.load();
   
   // Créer un utilisateur partenaire
   user testUser = new user();
   testUser.setId(1);
   testUser.setRole("partenaire");
   
   // Initialiser la session
   SessionManager.getInstance().setCurrentUser(testUser);
   ```

2. **Cliquer sur le bouton "E-commerce"**
   - La page GestionProduits s'ouvre
   - Le partenaire_id est automatiquement récupéré
   - Les produits du partenaire s'affichent

### Test 4 : Navigation depuis UserHome.fxml

1. **Modifier mainfx.java pour charger UserHome**
   ```java
   FXMLLoader loader = new FXMLLoader(getClass().getResource("/UserHome.fxml"));
   Parent root = loader.load();
   
   // Créer un utilisateur client
   user testUser = new user();
   testUser.setId(2);
   testUser.setRole("client");
   
   // Initialiser la session
   SessionManager.getInstance().setCurrentUser(testUser);
   ```

2. **Cliquer sur le bouton "Catalogue"**
   - La page CatalogueClient s'ouvre
   - Tous les produits s'affichent

## 📊 Structure de la Base de Données Requise

### Table `user`
```sql
CREATE TABLE user (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    prenom VARCHAR(100),
    email VARCHAR(100),
    num INT,
    role VARCHAR(50)
);
```

### Table `partenaire`
```sql
CREATE TABLE partenaire (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    nom_entreprise VARCHAR(200),
    responsable_nom VARCHAR(100),
    statut VARCHAR(50),
    FOREIGN KEY (user_id) REFERENCES user(id)
);
```

### Table `client`
```sql
CREATE TABLE client (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    nom VARCHAR(100),
    prenom VARCHAR(100),
    email VARCHAR(100),
    FOREIGN KEY (user_id) REFERENCES user(id)
);
```

### Table `produits`
```sql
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

## 🔍 Points de Vérification

### Pour le Partenaire
- [ ] Le partenaire peut accéder à "Gestion Produits"
- [ ] Le partenaire_id est correctement récupéré (vérifier les logs console)
- [ ] Le partenaire peut ajouter un produit
- [ ] Le partenaire voit uniquement SES produits
- [ ] Le partenaire peut modifier/supprimer ses produits

### Pour le Client
- [ ] Le client peut accéder au "Catalogue"
- [ ] TOUS les produits de tous les partenaires s'affichent
- [ ] Les produits en rupture de stock sont visibles avec le label "Rupture de stock"
- [ ] Le client peut ajouter au panier les produits en stock
- [ ] La recherche fonctionne sur tous les produits

## 🐛 Dépannage

### Erreur "Aucun partenaire trouvé"
- Vérifier que la table `partenaire` contient un enregistrement avec le bon `user_id`
- Vérifier les logs console pour voir l'ID utilisateur

### Erreur "Partenaire non identifié"
- Vérifier que SessionManager.setCurrentUser() est appelé
- Vérifier que l'utilisateur a le bon rôle ("partenaire")

### Le catalogue est vide
- Vérifier que la table `produits` contient des données
- Vérifier les logs console pour voir combien de produits sont chargés

### Les produits ne s'affichent pas
- Vérifier la connexion à la base de données
- Vérifier que ProductService.afficher() retourne des données
