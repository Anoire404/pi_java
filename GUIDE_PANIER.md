# Guide du Panier - Flux Client Complet

## ✅ Fonctionnalités Ajoutées

Le système de panier est maintenant complètement accessible depuis l'interface client :

1. **Bouton Panier dans UserHome** - Accès direct au panier depuis le menu principal
2. **Bouton "Mon Panier" dans le Catalogue** - Navigation rapide après ajout de produits
3. **Ajout au panier depuis le Catalogue** - Avec sélection de quantité

## 🛒 Flux Complet du Client

### Étape 1 : Accéder au Catalogue

1. Lancez l'application (mode Client)
2. Dans `UserHome`, cliquez sur **"🧾 Catalogue"**
3. Tous les produits s'affichent

### Étape 2 : Ajouter des Produits au Panier

Dans le catalogue :
1. Sélectionnez la quantité avec le spinner (↑↓)
2. Cliquez sur **"Ajouter au panier"**
3. Un message de confirmation s'affiche
4. Le produit est ajouté à votre panier

### Étape 3 : Voir le Panier

Deux options :
- **Option A** : Cliquez sur **"🛒 Mon Panier"** en haut du catalogue
- **Option B** : Retournez à `UserHome` et cliquez sur **"🛒 Panier"**

### Étape 4 : Gérer le Panier

Dans la page Panier, vous pouvez :
- ✅ Voir tous les produits ajoutés
- ✅ Modifier les quantités
- ✅ Supprimer des articles
- ✅ Voir le total
- ✅ Passer commande

## 📊 Structure des Tables Nécessaires

### Table `panier`
```sql
CREATE TABLE panier (
    id INT PRIMARY KEY AUTO_INCREMENT,
    client_id INT,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (client_id) REFERENCES client(id)
);
```

### Table `panier_item`
```sql
CREATE TABLE panier_item (
    id INT PRIMARY KEY AUTO_INCREMENT,
    panier_id INT,
    produit_id INT,
    quantite INT,
    prix_unitaire DOUBLE,
    FOREIGN KEY (panier_id) REFERENCES panier(id),
    FOREIGN KEY (produit_id) REFERENCES produits(id)
);
```

## 🎯 Navigation Complète

```
UserHome (Menu Principal)
    ↓
    ├─→ 🧾 Catalogue
    │       ↓
    │       ├─→ Ajouter au panier (produit ajouté)
    │       └─→ 🛒 Mon Panier
    │               ↓
    │               └─→ Voir/Modifier/Supprimer articles
    │
    └─→ 🛒 Panier (accès direct)
            ↓
            └─→ Voir/Modifier/Supprimer articles
```

## 🧪 Test du Flux Complet

### 1. Préparer les Données

```sql
-- Créer un client (si pas déjà fait)
INSERT INTO user (name, prenom, email, num, role) 
VALUES ('Martin', 'Sophie', 'client@test.com', 622222222, 'client');

SET @client_user_id = LAST_INSERT_ID();

INSERT INTO client (id, user_id, nom, prenom, email) 
VALUES (1, @client_user_id, 'Martin', 'Sophie', 'client@test.com');

-- Créer un partenaire avec des produits
INSERT INTO user (name, prenom, email, num, role) 
VALUES ('Boutique', 'Test', 'partenaire@test.com', 611111111, 'partenaire');

SET @partenaire_user_id = LAST_INSERT_ID();

INSERT INTO partenaire (id, user_id, nom_entreprise, responsable_nom, statut) 
VALUES (1, @partenaire_user_id, 'Ma Boutique', 'Test', 'actif');

-- Ajouter des produits
INSERT INTO produits (nom, description, prix, quantite, partenaire_id, statut) 
VALUES 
('Laptop', 'Ordinateur portable', 899.99, 10, 1, 'actif'),
('Souris', 'Souris sans fil', 29.99, 50, 1, 'actif'),
('Clavier', 'Clavier mécanique', 79.99, 25, 1, 'actif');
```

### 2. Tester le Flux

1. **Lancer l'application** (mode Client - `UserHome.fxml`)
   - Console : `✅ Auto-connexion client ID: 1`

2. **Aller au Catalogue**
   - Cliquer sur "🧾 Catalogue"
   - Voir tous les produits

3. **Ajouter au Panier**
   - Sélectionner quantité : 2
   - Cliquer "Ajouter au panier" sur "Laptop"
   - Message : "2 x Laptop ajouté(s) au panier"
   - Répéter pour d'autres produits

4. **Voir le Panier**
   - Cliquer sur "🛒 Mon Panier" (en haut)
   - Voir les articles ajoutés
   - Voir le total

5. **Modifier le Panier**
   - Changer la quantité d'un article
   - Supprimer un article
   - Le total se met à jour automatiquement

## 🔍 Vérification Base de Données

### Voir le panier d'un client

```sql
-- Voir le panier du client ID=1
SELECT 
    p.nom as produit,
    pi.quantite,
    pi.prix_unitaire,
    (pi.quantite * pi.prix_unitaire) as sous_total
FROM panier_item pi
JOIN panier pa ON pi.panier_id = pa.id
JOIN produits p ON pi.produit_id = p.id
WHERE pa.client_id = 1;
```

### Voir le total du panier

```sql
SELECT 
    SUM(pi.quantite * pi.prix_unitaire) as total_panier
FROM panier_item pi
JOIN panier pa ON pi.panier_id = pa.id
WHERE pa.client_id = 1;
```

## 🐛 Dépannage

### "Client non identifié" lors de l'ajout au panier

**Cause :** Le client n'existe pas dans la table `client`

**Solution :**
```sql
-- Vérifier le client
SELECT * FROM client WHERE id = 1;

-- Si absent, créer (voir section Préparer les Données)
```

### Le panier est vide alors que j'ai ajouté des produits

**Cause :** Problème de `client_id` ou `panier_id`

**Solution :**
```sql
-- Vérifier les paniers
SELECT * FROM panier WHERE client_id = 1;

-- Vérifier les items
SELECT * FROM panier_item WHERE panier_id IN (
    SELECT id FROM panier WHERE client_id = 1
);
```

### Erreur lors de l'ouverture du panier

**Cause :** Fichier `Panier.fxml` introuvable ou `PanierController` mal configuré

**Solution :**
- Vérifier que `src/main/resources/Panier.fxml` existe
- Vérifier que le contrôleur est bien `controller.PanierController`

## ✨ Fonctionnalités du Panier

Le `PanierController` offre :

- ✅ **Affichage** : Liste de tous les articles avec image, nom, prix, quantité
- ✅ **Modification** : Changer la quantité d'un article
- ✅ **Suppression** : Retirer un article du panier
- ✅ **Total** : Calcul automatique du montant total
- ✅ **Validation** : Bouton pour passer commande
- ✅ **Vider** : Bouton pour vider tout le panier

## 🎓 Prochaines Étapes

Pour compléter le système e-commerce :

1. **Commandes** : Créer la page "Mes Commandes"
2. **Paiement** : Intégrer un système de paiement
3. **Historique** : Voir l'historique des achats
4. **Notifications** : Alertes pour les commandes
5. **Suivi** : Tracking des livraisons

## 📱 Interface Utilisateur

### UserHome (Menu Principal)
```
┌─────────────────────────────────────┐
│  ✈️ Nexora — Espace Utilisateur     │
├─────────────────────────────────────┤
│  [🧾 Catalogue]  [🛒 Panier]        │
│  [🎯 Activités]  [🧭 Destination]   │
│  [⭐ Avis]                           │
└─────────────────────────────────────┘
```

### Catalogue
```
┌─────────────────────────────────────┐
│  CATALOGUE PRODUITS    [🛒 Mon Panier]│
├─────────────────────────────────────┤
│  Nom    | Description | Prix | Stock│
│  Laptop | Portable    | 899€ | [↑↓] [Ajouter]│
│  Souris | Sans fil    | 29€  | [↑↓] [Ajouter]│
└─────────────────────────────────────┘
```

### Panier
```
┌─────────────────────────────────────┐
│  MON PANIER                          │
├─────────────────────────────────────┤
│  Laptop    | 2x | 899€ | [Modifier] [X]│
│  Souris    | 1x | 29€  | [Modifier] [X]│
├─────────────────────────────────────┤
│  TOTAL: 1827.98 €                    │
│  [Vider Panier]  [Commander]         │
└─────────────────────────────────────┘
```

Bon shopping ! 🛒✨
