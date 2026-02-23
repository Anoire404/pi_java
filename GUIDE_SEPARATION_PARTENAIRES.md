# 🔐 Guide - Séparation des Données par Partenaire

## 📋 Principe

### Règle de séparation :
- ✅ **Chaque partenaire** voit UNIQUEMENT ses propres activités et demandes
- ✅ **Les clients** voient TOUTES les activités avec les informations du partenaire

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    BASE DE DONNÉES                       │
└─────────────────────────────────────────────────────────┘

┌──────────────────┐         ┌──────────────────┐
│   PARTENAIRE     │         │    ACTIVITE      │
├──────────────────┤         ├──────────────────┤
│ id               │◄────────│ partenaire_id    │
│ nom              │         │ nom              │
│ email            │         │ type             │
│ telephone        │         │ lieu             │
└──────────────────┘         │ date_activite    │
                             │ prix             │
                             └──────────────────┘
```

## 🔄 Flux de données

### Partenaire "Ilef" (ID=1) se connecte :
```
1. Ilef se connecte
2. Son ID partenaire = 1
3. Requête SQL: SELECT * FROM activite WHERE partenaire_id = 1
4. Résultat: Uniquement les activités d'Ilef
```

### Partenaire "Rahma" (ID=2) se connecte :
```
1. Rahma se connecte
2. Son ID partenaire = 2
3. Requête SQL: SELECT * FROM activite WHERE partenaire_id = 2
4. Résultat: Uniquement les activités de Rahma
```

### Client se connecte :
```
1. Client se connecte
2. Requête SQL: 
   SELECT a.*, p.nom, p.email, p.telephone 
   FROM activite a 
   JOIN partenaire p ON a.partenaire_id = p.id
3. Résultat: TOUTES les activités avec infos partenaire
```

## 📊 Exemple concret

### Base de données :

**Table partenaire**
```
┌────┬─────────────────┬──────────────────┬─────────────────┐
│ id │ nom             │ email            │ telephone       │
├────┼─────────────────┼──────────────────┼─────────────────┤
│ 1  │ Ilef Travel     │ ilef@nexora.tn   │ +216 20 123 456 │
│ 2  │ Rahma Adventures│ rahma@nexora.tn  │ +216 22 456 789 │
│ 3  │ Ahmed Tours     │ ahmed@nexora.tn  │ +216 24 789 012 │
└────┴─────────────────┴──────────────────┴─────────────────┘
```

**Table activite**
```
┌────┬──────────────────┬────────┬──────────┬──────────────┬───────┬──────────────┐
│ id │ nom              │ type   │ lieu     │ date_activite│ prix  │ partenaire_id│
├────┼──────────────────┼────────┼──────────┼──────────────┼───────┼──────────────┤
│ 1  │ Randonnée Chambi │ Sport  │ Kasserine│ 2026-03-15   │ 45.00 │ 1 (Ilef)     │
│ 2  │ Musée Bardo      │ Culture│ Tunis    │ 2026-03-20   │ 15.00 │ 1 (Ilef)     │
│ 3  │ Safari Désert    │ Aventure│ Tozeur  │ 2026-04-10   │ 120.00│ 2 (Rahma)    │
│ 4  │ Plongée Tabarka  │ Sport  │ Tabarka  │ 2026-04-15   │ 80.00 │ 2 (Rahma)    │
│ 5  │ Visite Carthage  │ Culture│ Tunis    │ 2026-04-20   │ 25.00 │ 3 (Ahmed)    │
└────┴──────────────────┴────────┴──────────┴──────────────┴───────┴──────────────┘
```

### Ce que voit chaque utilisateur :

#### Ilef (partenaire_id = 1) voit :
```
✅ Randonnée Chambi
✅ Musée Bardo
❌ Safari Désert (appartient à Rahma)
❌ Plongée Tabarka (appartient à Rahma)
❌ Visite Carthage (appartient à Ahmed)
```

#### Rahma (partenaire_id = 2) voit :
```
❌ Randonnée Chambi (appartient à Ilef)
❌ Musée Bardo (appartient à Ilef)
✅ Safari Désert
✅ Plongée Tabarka
❌ Visite Carthage (appartient à Ahmed)
```

#### Client voit :
```
✅ Randonnée Chambi (par Ilef Travel - ilef@nexora.tn - +216 20 123 456)
✅ Musée Bardo (par Ilef Travel - ilef@nexora.tn - +216 20 123 456)
✅ Safari Désert (par Rahma Adventures - rahma@nexora.tn - +216 22 456 789)
✅ Plongée Tabarka (par Rahma Adventures - rahma@nexora.tn - +216 22 456 789)
✅ Visite Carthage (par Ahmed Tours - ahmed@nexora.tn - +216 24 789 012)
```

## 🔧 Modifications effectuées

### 1. Entité Activite.java
```java
// Ajout des champs pour les infos du partenaire
private String partenaireNom;
private String partenaireEmail;
private String partenaireTelephone;
```

### 2. ActiviteService.java
```java
// Requête avec JOIN pour récupérer les infos du partenaire
SELECT a.*, p.nom as partenaire_nom, p.email as partenaire_email, 
       p.telephone as partenaire_telephone 
FROM activite a 
LEFT JOIN partenaire p ON a.partenaire_id = p.id
```

### 3. GestionActivitesPartenaireController.java
```java
// Méthode pour définir l'ID du partenaire connecté
public void setPartenaireId(int partenaireId) {
    this.partenaireId = partenaireId;
    loadActivites(); // Charge uniquement ses activités
}
```

### 4. ActivitesClient.fxml
```xml
<!-- Ajout d'une section pour afficher les infos du partenaire -->
<VBox spacing="5" style="-fx-background-color: #F3F4F6;">
    <Label text="Informations du Partenaire"/>
    <Label fx:id="partenaireNomLabel"/>
    <Label fx:id="partenaireEmailLabel"/>
    <Label fx:id="partenaireTelLabel"/>
</VBox>
```

### 5. ActivitesClientController.java
```java
// Affichage des informations du partenaire
partenaireNomLabel.setText("📍 Partenaire: " + activite.getPartenaireNom());
partenaireEmailLabel.setText("✉️ Email: " + activite.getPartenaireEmail());
partenaireTelLabel.setText("📞 Téléphone: " + activite.getPartenaireTelephone());
```

## 📝 Étapes d'installation

### Étape 1 : Mettre à jour la base de données
```sql
-- Exécuter le script update_tables_partenaire.sql
mysql -u votre_utilisateur -p votre_base < update_tables_partenaire.sql
```

Ou copiez-collez le contenu dans votre client MySQL.

### Étape 2 : Vérifier les partenaires
```sql
SELECT * FROM partenaire;
```

Vous devriez voir :
- Ilef Travel (ID=1)
- Rahma Adventures (ID=2)
- Ahmed Tours (ID=3)

### Étape 3 : Lier les utilisateurs aux partenaires

Vous devez avoir une table `user` qui contient un champ `partenaire_id` ou créer une relation.

**Option A : Si la table user a déjà un champ partenaire_id**
```sql
-- Mettre à jour les utilisateurs existants
UPDATE user SET partenaire_id = 1 WHERE email = 'ilef@example.com';
UPDATE user SET partenaire_id = 2 WHERE email = 'rahma@example.com';
```

**Option B : Créer une table de liaison**
```sql
CREATE TABLE user_partenaire (
    user_id INT,
    partenaire_id INT,
    PRIMARY KEY (user_id),
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (partenaire_id) REFERENCES partenaire(id)
);
```

### Étape 4 : Modifier le code pour passer l'ID du partenaire

Dans votre système de connexion, après qu'un partenaire se connecte, vous devez :

```java
// Exemple dans LoginController ou DashboardPartenaireController
int partenaireId = getPartenaireIdFromUser(currentUser);

// Passer l'ID au contrôleur des activités
GestionActivitesPartenaireController controller = loader.getController();
controller.setPartenaireId(partenaireId);
```

## 🧪 Tests

### Test 1 : Connexion Partenaire Ilef
1. Se connecter avec le compte d'Ilef
2. Aller dans "Gestion Activités"
3. Vérifier que seules les activités d'Ilef s'affichent
4. Ajouter une nouvelle activité
5. Vérifier qu'elle est bien liée à Ilef (partenaire_id = 1)

### Test 2 : Connexion Partenaire Rahma
1. Se déconnecter
2. Se connecter avec le compte de Rahma
3. Aller dans "Gestion Activités"
4. Vérifier que seules les activités de Rahma s'affichent
5. Vérifier que les activités d'Ilef ne sont PAS visibles

### Test 3 : Connexion Client
1. Se connecter en tant que client
2. Aller dans "Activités"
3. Vérifier que TOUTES les activités s'affichent
4. Sélectionner une activité
5. Vérifier que les informations du partenaire s'affichent :
   - Nom du partenaire
   - Email du partenaire
   - Téléphone du partenaire

### Test 4 : Demandes de participation
1. Client envoie une demande pour une activité d'Ilef
2. Se connecter en tant qu'Ilef
3. Cliquer sur "Voir les participants" pour cette activité
4. Vérifier que la demande du client s'affiche
5. Se connecter en tant que Rahma
6. Vérifier que Rahma ne voit PAS cette demande

## 🔒 Sécurité

### Points importants :
1. ✅ Chaque partenaire ne peut voir que ses propres données
2. ✅ Les requêtes SQL filtrent par `partenaire_id`
3. ✅ Les clients voient tout mais ne peuvent pas modifier
4. ✅ Les informations sensibles du partenaire sont visibles uniquement pour les clients intéressés

### Recommandations :
- Toujours vérifier l'ID du partenaire avant toute opération
- Ne jamais exposer l'ID du partenaire dans l'URL
- Valider les permissions côté serveur
- Logger les accès pour audit

## 📊 Requêtes SQL utilisées

### Pour le partenaire (voir ses activités) :
```sql
SELECT a.*, p.nom as partenaire_nom, p.email as partenaire_email, 
       p.telephone as partenaire_telephone 
FROM activite a 
LEFT JOIN partenaire p ON a.partenaire_id = p.id 
WHERE a.partenaire_id = ?
ORDER BY a.date_activite DESC
```

### Pour le client (voir toutes les activités) :
```sql
SELECT a.*, p.nom as partenaire_nom, p.email as partenaire_email, 
       p.telephone as partenaire_telephone 
FROM activite a 
LEFT JOIN partenaire p ON a.partenaire_id = p.id 
WHERE a.date_activite >= CURDATE()
ORDER BY a.date_activite
```

### Pour les participants d'une activité :
```sql
SELECT * FROM participation_demande 
WHERE activite_id = ?
ORDER BY date_demande DESC
```

---

**Important** : Assurez-vous que chaque partenaire a un ID unique dans la table `partenaire` et que cet ID est correctement lié à son compte utilisateur !
