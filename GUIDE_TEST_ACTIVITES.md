# Guide de Test - Système d'Activités

## ✅ Modifications effectuées

### 1. Interface Partenaire/Employé
- **Fichier modifié**: `src/main/java/controller/pageController.java`
- **Changement**: Le bouton "📅 Gestion Activités" dans `Homeemploye.fxml` charge maintenant `GestionActivitesPartenaire.fxml`

### 2. Interface Client
- **Fichiers modifiés**: 
  - `src/main/resources/DashboardClient.fxml` - Ajout du bouton "🎯 Activités"
  - `src/main/java/controller/DashboardClientController.java` - Ajout de la méthode `showActivites()`
  - `src/main/java/controller/ActivitesClientController.java` - Ajout de la méthode `setClientId()`

## 🧪 Comment tester

### Test 1: Interface Partenaire/Employé

1. **Lancer l'application**
2. **Se connecter en tant qu'employé/partenaire**
3. **Accéder au menu principal** (Homeemploye)
4. **Cliquer sur "📅 Gestion Activités"**
5. **Vérifier que l'interface s'affiche** avec:
   - Formulaire d'ajout d'activité (gauche)
   - Tableau des activités (droite)
   - Champs: Nom, Type, Lieu, Date, Prix, Nombre de places, Image

### Test 2: Ajouter une activité

1. **Remplir le formulaire**:
   - Nom: "Randonnée au Djebel Chambi"
   - Type: Sélectionner "Sport"
   - Lieu: Sélectionner "Kasserine"
   - Date: Choisir une date future (ex: 15/03/2026)
   - Prix: 45.00
   - Nombre de places: 20
   - Image: Cliquer sur "Parcourir..." et sélectionner une image

2. **Cliquer sur "Ajouter"**
3. **Vérifier**:
   - Message de succès
   - L'activité apparaît dans le tableau
   - Les champs sont vidés

### Test 3: Modifier une activité

1. **Cliquer sur une activité** dans le tableau
2. **Les champs se remplissent** automatiquement
3. **Modifier** un ou plusieurs champs (ex: changer le prix)
4. **Cliquer sur "Modifier"**
5. **Vérifier** que les changements sont sauvegardés

### Test 4: Supprimer une activité

1. **Sélectionner une activité** dans le tableau
2. **Cliquer sur "Supprimer"**
3. **Confirmer** la suppression
4. **Vérifier** que l'activité disparaît du tableau

### Test 5: Interface Client

1. **Se déconnecter** de l'espace employé
2. **Se connecter en tant que client**
3. **Dans le dashboard client**, cliquer sur "🎯 Activités"
4. **Vérifier que l'interface s'affiche** avec:
   - Liste des activités (gauche)
   - Détails de l'activité sélectionnée (droite)
   - Formulaire de participation

### Test 6: Participer à une activité (Client)

1. **Sélectionner une activité** dans la liste
2. **Vérifier les détails** affichés:
   - Image
   - Nom, type, lieu, date
   - Prix
   - Places disponibles

3. **Remplir le formulaire**:
   - Nom: "Ahmed Ben Ali"
   - Email: "ahmed@example.com"
   - Téléphone: "+216 20 123 456"

4. **Cliquer sur "Envoyer Demande"**
5. **Vérifier** le message de succès

### Test 7: Effectuer le paiement (Client)

1. **Après avoir envoyé la demande**
2. **Sélectionner la méthode de paiement**: "Carte Bancaire"
3. **Cliquer sur "Payer"**
4. **Vérifier**:
   - Message de succès avec référence de transaction
   - Le bouton "Payer" se désactive
   - Les places disponibles diminuent de 1

### Test 8: Voir les participants (Partenaire)

1. **Retourner à l'espace partenaire**
2. **Aller dans "Gestion Activités"**
3. **Sélectionner une activité** qui a des participants
4. **Cliquer sur "Voir les participants"**
5. **Vérifier** l'affichage:
   - Nom du client
   - Email
   - Téléphone
   - Statut de la demande
   - Statut du paiement

## ⚠️ Points à vérifier avant de tester

### 1. Base de données
```sql
-- Vérifier que les tables existent
SHOW TABLES LIKE 'activite';
SHOW TABLES LIKE 'participation_demande';
SHOW TABLES LIKE 'paiement';

-- Si elles n'existent pas, exécuter:
SOURCE database_activites.sql;
```

### 2. Connexion à la base de données
Vérifier `src/main/java/com/pi/utils/mydatabase.java`:
- URL correcte
- Utilisateur et mot de passe corrects
- Base de données existe

### 3. Compilation
```bash
# Dans IntelliJ IDEA:
Build > Rebuild Project

# Ou via Maven:
mvn clean compile
```

## 🐛 Résolution des problèmes

### Problème: "Impossible de charger la fenêtre"
**Solution**: Vérifier que le fichier FXML existe dans `src/main/resources/`

### Problème: "Foreign key constraint fails"
**Solution**: 
1. Vérifier que les tables `partenaire` et `client` existent
2. Vérifier que l'ID utilisé existe dans ces tables
3. Modifier temporairement les IDs dans les contrôleurs

### Problème: "Image ne s'affiche pas"
**Solution**: 
1. Vérifier que le chemin du fichier est correct
2. Utiliser un chemin absolu pour tester
3. Vérifier les permissions du fichier

### Problème: "Date invalide"
**Solution**: 
- La date doit être dans le futur
- Vérifier le format de date dans la base de données

## 📊 Données de test suggérées

### Activité 1: Sport
- Nom: "Randonnée au Djebel Chambi"
- Type: Sport
- Lieu: Kasserine
- Date: 15/03/2026
- Prix: 45.00 TND
- Places: 20

### Activité 2: Culture
- Nom: "Visite du Musée du Bardo"
- Type: Culture
- Lieu: Tunis
- Date: 20/03/2026
- Prix: 15.00 TND
- Places: 30

### Activité 3: Aventure
- Nom: "Safari dans le désert"
- Type: Aventure
- Lieu: Tozeur
- Date: 10/04/2026
- Prix: 120.00 TND
- Places: 15

## ✨ Fonctionnalités implémentées

### Côté Partenaire:
- ✅ Ajouter une activité avec tous les détails
- ✅ Modifier une activité existante
- ✅ Supprimer une activité
- ✅ Voir la liste de toutes ses activités
- ✅ Sélection de type d'activité (ComboBox)
- ✅ Sélection de lieu (tous les gouvernorats tunisiens)
- ✅ Sélection d'image depuis le PC
- ✅ Validation de date (uniquement dates futures)
- ✅ Voir les participants d'une activité

### Côté Client:
- ✅ Voir toutes les activités disponibles
- ✅ Voir les détails d'une activité (image, infos, prix)
- ✅ Envoyer une demande de participation
- ✅ Effectuer le paiement
- ✅ Sélection de méthode de paiement
- ✅ Validation des informations (email, téléphone)
- ✅ Vérification des places disponibles
- ✅ Génération de référence de transaction

## 📝 Prochaines étapes (optionnel)

1. **Ajouter des filtres** pour les clients (par type, lieu, prix)
2. **Ajouter une recherche** par nom d'activité
3. **Implémenter les notifications** par email
4. **Ajouter un historique** des participations pour le client
5. **Ajouter des statistiques** pour le partenaire
6. **Implémenter l'upload d'images** vers un serveur
7. **Ajouter un système de notation** des activités

Bon test ! 🚀
