# NEXORA Desktop — Projet Intégré (PI) | Esprit School of Engineering

Application de bureau **JavaFX** de la plateforme NEXORA (tourisme & e-commerce). Elle partage la **même base de données MySQL** que l'application web Symfony, ce qui permet une synchronisation en temps réel entre le web et le desktop.

## 🏫 Contexte académique
- **École :** Esprit School of Engineering
- **Encadrant :** M. Moetaz El Hechmi
- **Type de projet :** Projet Intégré (PI)
- **Application web (même projet) :** [nexora.alwaysdata.net](https://nexora.alwaysdata.net)

## ⚙️ Stack technique
| Couche | Technologie |
|---|---|
| Langage | Java 17 |
| Interface | JavaFX 17 (FXML + CSS) |
| Accès aux données | JDBC (MySQL 8.4) |
| IA | Gemini API |
| Authentification | Session Manager |
| Build | Maven |

## 🚀 Fonctionnalités
**🛍️ E-commerce**
- Ajout de produits avec variantes (taille, couleur…) par les partenaires
- Synchronisation en temps réel des produits avec le web
- Panier client partagé entre web et desktop
- Gestion des commandes, codes promo, paiement

**🎯 Activités & excursions**
- Consultation et filtrage par type, lieu, date
- Demandes de participation avec workflow d'acceptation par le partenaire
- Paiement (Konnect, carte bancaire, espèces)

**🌍 Destinations**
- Exploration des destinations avec images et descriptions, discussions et avis

**⭐ Avis & commentaires**
- Notes de 1 à 5 étoiles, analyse de sentiment via Gemini AI
- Suggestions de réponses pour les partenaires générées par l'IA
- CRUD complet des commentaires

**📋 Réclamations**
- Dépôt de réclamations liées aux activités, suivi complet pour partenaires et admins

**🔔 Notifications**
- Notifications multi-plateformes en temps réel avec compteur (badge)

**🤖 Chatbot IA**
- Recherche vocale avec extraction de mots-clés par Gemini
- Recommandations de produits selon le budget

**🔐 Authentification**
- Email / mot de passe (bcrypt), reconnaissance faciale, empreinte digitale
- Google OAuth 2.0, double authentification (2FA)
- Protection anti brute-force (blocage progressif)

**📊 Tableau de bord admin**
- Gestion des utilisateurs (blocage, rôles), modération de contenu toxique
- Statistiques de ventes et de partenaires, gestion des codes promo

## 🗄️ Base de données
Tables partagées avec l'application web : `users`, `produit_parent`, `produit_variant`, `panier`, `participation_demande`, `avis`, `commentaire`, `avis_reponse`, `paiement`, `notification`.

## 🛠️ Installation
**Prérequis :** Java 17+, Maven, MySQL 8.4

```bash
git clone https://github.com/Anoire404/pi_java.git
cd pi_java
```

Configurer la connexion dans `src/main/java/com/pi/utils/mydatabase.java` :

```java
URL = "jdbc:mysql://localhost:3306/java"
USERNAME = "root"
PASSWORD = ""
```

Lancer l'application :

```bash
mvn javafx:run
```

> ⚠️ L'application web et l'application desktop doivent pointer vers la **même** base MySQL.

## 👥 Équipe
Projet Intégré — Esprit School of Engineering, encadré par M. Moetaz El Hechmi.
