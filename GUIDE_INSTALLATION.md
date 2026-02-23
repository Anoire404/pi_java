# Guide d'Installation - Système de Gestion d'Activités

## Étape 1 : Créer les tables dans la base de données

Exécutez le script SQL `database_activites.sql` dans votre base de données MySQL :

```sql
-- Ouvrez MySQL Workbench ou utilisez la ligne de commande
mysql -u votre_utilisateur -p votre_base_de_donnees < database_activites.sql
```

Ou copiez-collez le contenu du fichier dans votre client MySQL.

## Étape 2 : Vérifier les dépendances Maven

Assurez-vous que votre `pom.xml` contient les dépendances JavaFX et MySQL :

```xml
<dependency>
    <groupId>org.openjfx</groupId>
    <artifactId>javafx-controls</artifactId>
    <version>20.0.2</version>
</dependency>
<dependency>
    <groupId>org.openjfx</groupId>
    <artifactId>javafx-fxml</artifactId>
    <version>20.0.2</version>
</dependency>
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>8.0.33</version>
</dependency>
```

## Étape 3 : Compiler le projet

Dans IntelliJ IDEA :
1. Cliquez sur le bouton Maven (à droite)
2. Développez "Lifecycle"
3. Double-cliquez sur "clean" puis "compile"

Ou utilisez le menu : Build > Rebuild Project

## Étape 4 : Intégrer les nouvelles interfaces

### Pour l'interface Partenaire :

Ajoutez un bouton dans `DashboardPartenaire.fxml` ou votre menu partenaire :

```xml
<Button text="Gérer mes Activités" onAction="#ouvrirGestionActivites"/>
```

Dans `DashboardPartenaireController.java`, ajoutez :

```java
@FXML
private void ouvrirGestionActivites() {
    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/GestionActivitesPartenaire.fxml"));
        Parent root = loader.load();
        Stage stage = new Stage();
        stage.setTitle("Gestion des Activités");
        stage.setScene(new Scene(root));
        stage.show();
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```

### Pour l'interface Client :

Ajoutez un bouton dans `DashboardClient.fxml` ou votre menu client :

```xml
<Button text="Activités Disponibles" onAction="#ouvrirActivites"/>
```

Dans `DashboardClientController.java`, ajoutez :

```java
@FXML
private void ouvrirActivites() {
    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ActivitesClient.fxml"));
        Parent root = loader.load();
        Stage stage = new Stage();
        stage.setTitle("Activités Disponibles");
        stage.setScene(new Scene(root));
        stage.show();
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```

## Étape 5 : Configurer les IDs utilisateur

Dans les contrôleurs, remplacez les IDs hardcodés par les vrais IDs de session :

### GestionActivitesPartenaireController.java
```java
// Ligne 40 - Remplacez :
private int partenaireId = 1; // À récupérer de la session

// Par (exemple) :
private int partenaireId = SessionManager.getCurrentPartenaire().getId();
```

### ActivitesClientController.java
```java
// Ligne 30 - Remplacez :
private int clientId = 1; // À récupérer de la session

// Par (exemple) :
private int clientId = SessionManager.getCurrentClient().getId();
```

## Étape 6 : Ajouter le CSS (optionnel)

Ajoutez ces styles dans `src/main/resources/style.css` :

```css
.btn-primary {
    -fx-background-color: #2196F3;
    -fx-text-fill: white;
    -fx-padding: 10 20;
    -fx-cursor: hand;
}

.btn-success {
    -fx-background-color: #4CAF50;
    -fx-text-fill: white;
    -fx-padding: 10 20;
    -fx-cursor: hand;
}

.btn-warning {
    -fx-background-color: #FF9800;
    -fx-text-fill: white;
    -fx-padding: 10 20;
    -fx-cursor: hand;
}

.btn-danger {
    -fx-background-color: #f44336;
    -fx-text-fill: white;
    -fx-padding: 10 20;
    -fx-cursor: hand;
}

.btn-info {
    -fx-background-color: #00BCD4;
    -fx-text-fill: white;
    -fx-padding: 10 20;
    -fx-cursor: hand;
}

.header {
    -fx-background-color: #f5f5f5;
    -fx-border-color: #ddd;
    -fx-border-width: 0 0 1 0;
}
```

## Étape 7 : Tester l'application

1. Lancez l'application depuis IntelliJ
2. Connectez-vous en tant que Partenaire
3. Accédez à "Gérer mes Activités"
4. Créez une activité de test
5. Déconnectez-vous et connectez-vous en tant que Client
6. Accédez à "Activités Disponibles"
7. Testez l'envoi d'une demande et le paiement

## Résolution des problèmes courants

### Erreur de connexion à la base de données
Vérifiez `src/main/java/com/pi/utils/mydatabase.java` :
- URL de connexion correcte
- Nom d'utilisateur et mot de passe corrects
- Base de données existe

### Images ne s'affichent pas
- Vérifiez que le chemin du fichier est correct
- Assurez-vous que le fichier existe
- Testez avec un chemin absolu d'abord

### Erreur "Foreign key constraint fails"
- Assurez-vous que les tables `partenaire` et `client` existent
- Vérifiez que les IDs utilisés existent dans ces tables

## Fichiers créés

### Entités (src/main/java/com/pi/entities/)
- ✅ Activite.java
- ✅ ParticipationDemande.java
- ✅ Paiement.java

### Services (src/main/java/com/pi/entity/)
- ✅ ActiviteService.java
- ✅ ParticipationDemandeService.java
- ✅ PaiementService.java

### Contrôleurs (src/main/java/controller/)
- ✅ GestionActivitesPartenaireController.java
- ✅ ActivitesClientController.java
- ✅ ParticipantsController.java

### Vues FXML (src/main/resources/)
- ✅ GestionActivitesPartenaire.fxml
- ✅ ActivitesClient.fxml
- ✅ Participants.fxml

### Documentation
- ✅ database_activites.sql
- ✅ README_ACTIVITES.md
- ✅ GUIDE_INSTALLATION.md

## Support

Pour toute question, référez-vous au fichier README_ACTIVITES.md pour plus de détails sur les fonctionnalités.
