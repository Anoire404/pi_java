# Système de Gestion d'Activités

## Description
Ce système permet aux partenaires de créer et gérer des activités, et aux clients de consulter, participer et payer pour ces activités.

## Structure des Tables

### 1. Table `activite`
Stocke les informations des activités créées par les partenaires.
- **Champs**: id, nom, type, lieu, date_activite, images, prix, nombre_places, places_disponibles, partenaire_id, date_creation
- **Contraintes**: 
  - Date activité doit être dans le futur
  - Prix >= 0
  - Places disponibles <= nombre de places

### 2. Table `participation_demande`
Gère les demandes de participation des clients.
- **Champs**: id, activite_id, client_id, client_nom, client_email, client_telephone, statut, date_demande, paiement_effectue
- **Statuts possibles**: EN_ATTENTE, ACCEPTEE, REFUSEE

### 3. Table `paiement`
Gère les paiements des clients.
- **Champs**: id, demande_id, client_id, activite_id, montant, methode_paiement, statut, date_paiement, reference_transaction
- **Statuts possibles**: EN_COURS, COMPLETE, ECHOUE

## Fonctionnalités

### Pour les Partenaires (GestionActivitesPartenaire.fxml)
1. **Ajouter une activité**
   - Nom de l'activité
   - Type (Sport, Culture, Aventure, Gastronomie, Détente, Éducatif)
   - Lieu (sélection parmi les gouvernorats tunisiens)
   - Date (validation: date future uniquement)
   - Image (sélection depuis le PC)
   - Prix en TND
   - Nombre de places

2. **Modifier une activité**
   - Sélectionner l'activité dans le tableau
   - Modifier les informations
   - Cliquer sur "Modifier"

3. **Supprimer une activité**
   - Sélectionner l'activité
   - Cliquer sur "Supprimer"
   - Confirmer la suppression

4. **Voir les participants**
   - Affiche la liste des clients qui ont demandé à participer
   - Informations: nom, email, téléphone, statut, date demande, paiement
   - Actions: Accepter ou Refuser les demandes

### Pour les Clients (ActivitesClient.fxml)
1. **Consulter les activités**
   - Liste de toutes les activités disponibles
   - Filtrage automatique (uniquement les activités futures)

2. **Voir les détails**
   - Cliquer sur une activité pour voir:
     - Image
     - Nom, type, lieu
     - Date
     - Prix
     - Places disponibles

3. **Envoyer une demande de participation**
   - Remplir les informations personnelles:
     - Nom complet
     - Email
     - Téléphone
   - Cliquer sur "Envoyer Demande"

4. **Effectuer le paiement**
   - Après avoir envoyé la demande
   - Sélectionner la méthode de paiement:
     - Carte Bancaire
     - Espèces
     - Virement
     - Mobile Payment
   - Cliquer sur "Payer"
   - Recevoir une référence de transaction

5. **Voir mes participations**
   - Historique de toutes les participations
   - Statut des demandes
   - Détails des paiements

## Installation

### 1. Créer les tables dans la base de données
```sql
-- Exécuter le fichier database_activites.sql
mysql -u [username] -p [database_name] < database_activites.sql
```

### 2. Vérifier la connexion à la base de données
Assurez-vous que la classe `mydatabase.java` est correctement configurée avec vos paramètres de connexion.

### 3. Compiler le projet
```bash
mvn clean compile
```

### 4. Lancer l'application
```bash
mvn javafx:run
```

## Flux de Travail

### Scénario Partenaire:
1. Le partenaire se connecte
2. Accède à "Gestion des Activités"
3. Crée une nouvelle activité avec tous les détails
4. L'activité apparaît dans la liste
5. Peut modifier ou supprimer l'activité
6. Consulte les demandes de participation
7. Accepte ou refuse les demandes

### Scénario Client:
1. Le client se connecte
2. Accède à "Activités Disponibles"
3. Parcourt la liste des activités
4. Sélectionne une activité qui l'intéresse
5. Remplit ses informations personnelles
6. Envoie une demande de participation
7. Effectue le paiement
8. Reçoit une confirmation avec référence de transaction

## Validations Implémentées

### Côté Partenaire:
- Tous les champs obligatoires
- Date activité doit être dans le futur
- Prix et nombre de places doivent être des nombres valides
- Image doit être sélectionnée

### Côté Client:
- Tous les champs obligatoires
- Format email valide
- Vérification des places disponibles
- Demande doit être envoyée avant le paiement

## Améliorations Possibles

1. **Notifications**
   - Email au partenaire lors d'une nouvelle demande
   - Email au client lors de l'acceptation/refus
   - SMS de confirmation de paiement

2. **Filtres et Recherche**
   - Filtrer par type d'activité
   - Filtrer par lieu
   - Filtrer par prix
   - Recherche par nom

3. **Statistiques**
   - Dashboard pour le partenaire
   - Revenus par activité
   - Taux de remplissage
   - Activités les plus populaires

4. **Gestion des Images**
   - Upload vers un serveur
   - Galerie d'images multiples
   - Redimensionnement automatique

5. **Système de Notation**
   - Les clients peuvent noter les activités
   - Commentaires et avis
   - Moyenne des notes affichée

6. **Rappels**
   - Rappel automatique X jours avant l'activité
   - Rappel de paiement pour les demandes en attente

## Support

Pour toute question ou problème, contactez l'équipe de développement.
