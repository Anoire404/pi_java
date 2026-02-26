# 📊 Dashboards Statistiques - Guide d'Utilisation

## 🎯 Fonctionnalités Implémentées

### 1. Dashboard Partenaire
Le partenaire peut voir ses propres statistiques de vente:
- **Total Produits**: Nombre total de produits ajoutés
- **En Stock**: Produits disponibles
- **Rupture de Stock**: Produits épuisés
- **Commandes**: Nombre de commandes contenant ses produits
- **Revenu Total**: Montant total généré par ses ventes
- **Produit le Plus Vendu**: Meilleur produit avec quantité vendue
- **Graphique**: Ventes des 3 derniers mois

### 2. Dashboard Client
Le client peut voir son activité d'achat:
- **Mes Commandes**: Nombre total de commandes passées
- **Articles Achetés**: Nombre total d'articles
- **En Attente**: Commandes en attente de traitement
- **Total Dépensé**: Montant total de tous les achats
- **Produit Préféré**: Produit le plus acheté
- **Graphique**: Dépenses des 3 derniers mois

## 🚀 Comment Utiliser

### Pour le Partenaire:
1. Connectez-vous avec un compte **Partenaire** ou **Employé**
2. Dans le menu de gauche, cliquez sur **"📊 Mes Statistiques"**
3. Consultez vos statistiques en temps réel
4. Cliquez sur **"🔄 Actualiser"** pour rafraîchir les données

### Pour le Client:
1. Connectez-vous avec un compte **Client**
2. Dans le menu de gauche, cliquez sur **"📊 Mon Activité"**
3. Consultez votre historique d'achats
4. Cliquez sur **"🔄 Actualiser"** pour rafraîchir les données

## 🔧 Configuration de la Base de Données

### Étape 1: Ajouter le champ partenaire_id
Exécutez le script SQL suivant dans votre base de données:

```sql
ALTER TABLE produits 
ADD COLUMN IF NOT EXISTS partenaire_id INT DEFAULT NULL;
```

### Étape 2: Lier les produits existants aux partenaires
Si vous avez déjà des produits, associez-les à un partenaire:

```sql
-- Remplacez 1 par l'ID d'un partenaire existant
UPDATE produits SET partenaire_id = 1 WHERE partenaire_id IS NULL;
```

### Étape 3: Vérifier la structure
```sql
DESCRIBE produits;
```

Vous devriez voir la colonne `partenaire_id` dans la liste.

## 📋 Structure des Tables Requises

### Table: produits
```sql
CREATE TABLE produits (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(255) NOT NULL,
    description TEXT,
    prix DOUBLE NOT NULL,
    quantite INT NOT NULL,
    statut VARCHAR(50),
    image_url VARCHAR(500),
    partenaire_id INT,  -- NOUVEAU CHAMP
    FOREIGN KEY (partenaire_id) REFERENCES user(id)
);
```

### Table: commande
```sql
CREATE TABLE commande (
    id INT PRIMARY KEY AUTO_INCREMENT,
    client_nom VARCHAR(255) NOT NULL,
    date_commande DATE NOT NULL,
    total DOUBLE NOT NULL,
    statut VARCHAR(50) NOT NULL
);
```

### Table: commande_item
```sql
CREATE TABLE commande_item (
    id INT PRIMARY KEY AUTO_INCREMENT,
    commande_id INT NOT NULL,
    produit_nom VARCHAR(255) NOT NULL,
    quantite INT NOT NULL,
    prix_unitaire DOUBLE NOT NULL,
    sous_total DOUBLE NOT NULL,
    FOREIGN KEY (commande_id) REFERENCES commande(id)
);
```

## 🎨 Fonctionnalités Visuelles

### Cartes Statistiques
- Design moderne avec ombres et dégradés
- Icônes emoji pour une meilleure lisibilité
- Couleurs différenciées par type de donnée

### Graphiques
- Barres horizontales colorées
- Affichage des 3 derniers mois
- Échelle automatique selon les valeurs

### Conseils et Informations
- Sections d'aide contextuelle
- Conseils pour améliorer les ventes (partenaire)
- Avantages fidélité (client)

## 🔍 Requêtes SQL Utilisées

### Statistiques Partenaire
```sql
-- Nombre de produits
SELECT COUNT(*) FROM produits WHERE partenaire_id = ?

-- Revenu total
SELECT SUM(ci.sous_total) 
FROM commande_item ci 
JOIN produits p ON ci.produit_nom = p.nom 
WHERE p.partenaire_id = ?

-- Produit le plus vendu
SELECT ci.produit_nom, SUM(ci.quantite) as total
FROM commande_item ci 
JOIN produits p ON ci.produit_nom = p.nom 
WHERE p.partenaire_id = ?
GROUP BY ci.produit_nom 
ORDER BY total DESC 
LIMIT 1
```

### Statistiques Client
```sql
-- Nombre de commandes
SELECT COUNT(*) FROM commande WHERE client_nom LIKE ?

-- Total dépensé
SELECT SUM(total) FROM commande WHERE client_nom LIKE ?

-- Produit préféré
SELECT ci.produit_nom, SUM(ci.quantite) as total
FROM commande_item ci 
JOIN commande c ON ci.commande_id = c.id 
WHERE c.client_nom LIKE ?
GROUP BY ci.produit_nom 
ORDER BY total DESC 
LIMIT 1
```

## 🐛 Dépannage

### Les statistiques ne s'affichent pas
1. Vérifiez que le champ `partenaire_id` existe dans la table `produits`
2. Assurez-vous que les produits ont un `partenaire_id` valide
3. Vérifiez les logs dans la console pour les erreurs SQL

### Le graphique est vide
- Normal si aucune vente dans les 3 derniers mois
- Créez des commandes de test pour voir le graphique

### Erreur "partenaire_id not found"
- Exécutez le script SQL `update_database.sql`
- Redémarrez l'application

## 📝 Notes Importantes

1. **Monnaie**: Tous les montants sont en TND (Dinar Tunisien)
2. **Format**: Les montants utilisent 3 décimales (ex: 123.456 TND)
3. **Période**: Les graphiques affichent les 3 derniers mois
4. **Temps réel**: Les statistiques se mettent à jour automatiquement

## 🎯 Prochaines Améliorations Possibles

- Export PDF des statistiques
- Graphiques plus avancés (courbes, camemberts)
- Comparaison avec période précédente
- Statistiques par catégorie de produits
- Prévisions de ventes
- Alertes automatiques (stock faible, etc.)

## ✅ Checklist de Vérification

- [ ] Champ `partenaire_id` ajouté à la table `produits`
- [ ] Produits existants liés à des partenaires
- [ ] Bouton "Mes Statistiques" visible pour les partenaires
- [ ] Bouton "Mon Activité" visible pour les clients
- [ ] Statistiques s'affichent correctement
- [ ] Graphiques fonctionnent
- [ ] Bouton "Actualiser" fonctionne

---

**Développé pour NEXORA** - Système de gestion e-commerce
