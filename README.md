# 🛍️ NEXORA - Plateforme E-commerce

Application JavaFX complète de gestion e-commerce avec système de variants, codes promotionnels et paiement en ligne.

## 📋 Fonctionnalités

### 🛒 E-commerce
- Gestion de produits avec système de variants (taille, couleur, etc.)
- Catalogue client avec filtres et recherche
- Panier d'achat intelligent
- Système de commandes complet
- Gestion de stock en temps réel

### 💰 Promotions & Paiement
- Codes promotionnels (pourcentage, montant fixe, livraison gratuite)
- Intégration API Konnect (Flouci) pour paiement en ligne
- Gestion des prix promotionnels par variant

### 🤖 Assistant Shopping
- Chatbot intelligent avec recherche par budget
- Recommandations de produits
- Affichage des promotions actives

### 👥 Multi-utilisateurs
- Interface Client (achat, panier, commandes)
- Interface Partenaire (gestion produits, codes promo)
- Authentification sécurisée

## 🚀 Technologies

- **Java 17** - Langage principal
- **JavaFX 20** - Interface graphique
- **MySQL** - Base de données
- **Maven** - Gestion des dépendances
- **API Konnect** - Paiement en ligne (Tunisie)

## 📦 Installation

### Prérequis
- JDK 17 ou supérieur
- MySQL 8.0 ou supérieur
- Maven 3.6 ou supérieur

### Configuration

1. **Cloner le projet**
```bash
git clone https://github.com/votre-username/nexora.git
cd nexora
```

2. **Créer la base de données**
```sql
CREATE DATABASE nexora_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. **Exécuter les scripts SQL** (dans l'ordre)
```bash
mysql -u root -p nexora_db < create_tables_variants.sql
mysql -u root -p nexora_db < create_table_promotions.sql
mysql -u root -p nexora_db < create_table_partenaire.sql
```

4. **Configurer la connexion** dans `src/main/java/com/pi/utils/mydatabase.java`
```java
private static final String URL = "jdbc:mysql://localhost:3306/nexora_db";
private static final String USER = "root";
private static final String PASSWORD = "votre_mot_de_passe";
```

5. **Compiler et lancer**
```bash
mvn clean install
mvn javafx:run
```

## 📁 Structure du Projet

```
nexora/
├── src/main/java/
│   ├── com/pi/
│   │   ├── entities/          # Entités métier
│   │   ├── entity/            # Services métier
│   │   ├── dto/               # Data Transfer Objects
│   │   ├── utils/             # Utilitaires (DB, API)
│   │   └── validation/        # Validateurs
│   └── controller/            # Contrôleurs JavaFX
├── src/main/resources/        # Fichiers FXML et CSS
├── images/                    # Images produits et catégories
├── *.sql                      # Scripts de création de tables
└── pom.xml                    # Configuration Maven
```

## 🗄️ Base de Données

### Tables Principales
- `users` - Utilisateurs (clients et partenaires)
- `partenaire` - Informations partenaires
- `produit_parent` - Produits génériques
- `produit_variant` - Variants de produits (SKU)
- `panier` / `panier_item` - Panier d'achat
- `commande` / `commande_item` - Commandes
- `code_promo` - Codes promotionnels
- `paiement` - Paiements

## 👤 Comptes de Test

### Client
- Email: `client@test.com`
- Password: `client123`

### Partenaire
- Email: `partenaire@test.com`
- Password: `test123`

## 🔧 Configuration API Konnect

Pour activer les paiements en ligne, configurez vos clés dans `KonnectPaymentAPI.java`:

```java
private static final String API_KEY = "VOTRE_CLE_API";
private static final String WALLET_ID = "VOTRE_WALLET_ID";
private static final boolean MODE_TEST = true; // false en production
```

## 📸 Captures d'écran

*(Ajoutez vos captures d'écran ici)*

## 🤝 Contribution

Les contributions sont les bienvenues! N'hésitez pas à ouvrir une issue ou une pull request.

## 📄 Licence

Ce projet est sous licence MIT.

## 👨‍💻 Auteur

Développé dans le cadre d'un projet académique.

## 📞 Support

Pour toute question ou problème, ouvrez une issue sur GitHub.

---

**Note**: Ce projet utilise l'API Konnect pour les paiements en Tunisie. Assurez-vous d'avoir un compte Konnect valide pour les transactions réelles.
