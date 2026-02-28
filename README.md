# NEXORA - Plateforme de Gestion d'Activités

## Description
Application JavaFX pour la gestion d'activités entre clients et partenaires avec système de notifications, paiements et génération de reçus PDF.

## Fonctionnalités Principales

### Pour les Clients
- Consultation et filtrage des activités disponibles
- Envoi de demandes de participation
- Suivi du statut des demandes (En attente, Acceptée, Refusée)
- Paiement en ligne avec génération de reçu PDF
- Système de notifications en temps réel
- Annulation de demandes

### Pour les Partenaires
- Création et gestion des activités
- Génération automatique de descriptions avec IA (HuggingFace)
- Gestion des demandes de participation (Accepter/Refuser)
- Visualisation des participants
- Notifications pour nouvelles demandes et paiements

### Système de Notifications
- Notifications en temps réel pour clients et partenaires
- Emails automatiques avec templates HTML
- Notifications pour: nouvelles demandes, acceptations, refus, paiements, annulations

### Système de Paiement
- Paiement par carte bancaire, espèces, virement, mobile payment
- Génération automatique de reçus PDF professionnels
- Envoi du reçu par email avec pièce jointe
- Notifications de confirmation de paiement

## Technologies Utilisées
- **JavaFX** - Interface utilisateur
- **MySQL** - Base de données
- **iText7** - Génération de PDF
- **JavaMail** - Envoi d'emails
- **HuggingFace API** - Génération de descriptions IA
- **Maven** - Gestion des dépendances

## Configuration

### Base de données
- Nom: `java`
- Host: `localhost:3306`
- Créer les tables nécessaires (voir structure dans le code)

### Email
Créer un fichier `src/main/resources/email.properties`:
```properties
mail.smtp.host=smtp.gmail.com
mail.smtp.port=587
mail.smtp.auth=true
mail.smtp.starttls.enable=true
mail.from=votre.email@gmail.com
mail.password=votre_mot_de_passe_app
mail.display.name=Nexora
mail.debug=false
```

## Compilation et Exécution

```bash
# Compiler
mvn clean compile

# Exécuter
mvn javafx:run
```

## Structure du Projet
```
src/main/java/
├── com/pi/
│   ├── entities/          # Entités (Activite, Paiement, Notification, etc.)
│   ├── entity/            # Services (ActiviteService, PaiementService, etc.)
│   └── utils/             # Utilitaires (EmailService, NotificationManager, PdfReceiptGenerator, etc.)
├── controller/            # Contrôleurs JavaFX
└── resources/             # Fichiers FXML et CSS
```

## Auteurs
Projet développé avec Nexora
