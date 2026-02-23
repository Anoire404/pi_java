# Comment Appliquer les Modifications

## Problème

Les modifications ont été faites dans le code mais ne sont pas visibles dans l'application en cours d'exécution.

## Solution: Recompiler et Relancer

### Méthode 1: Via IntelliJ IDEA (Recommandé)

1. **Arrêter l'application** si elle est en cours d'exécution
   - Cliquer sur le bouton Stop (carré rouge) dans IntelliJ

2. **Clean le projet**
   - Aller dans le menu: `Build` → `Clean Project`
   - Attendre que le nettoyage se termine

3. **Rebuild le projet**
   - Aller dans le menu: `Build` → `Rebuild Project`
   - Attendre la fin de la compilation (peut prendre 1-2 minutes)

4. **Relancer l'application**
   - Cliquer sur le bouton Run (triangle vert)
   - OU appuyer sur `Shift + F10`

### Méthode 2: Via Maven

1. **Arrêter l'application**

2. **Ouvrir le terminal Maven** dans IntelliJ
   - Cliquer sur l'onglet "Maven" à droite
   - OU `View` → `Tool Windows` → `Maven`

3. **Exécuter Clean**
   - Double-cliquer sur `Lifecycle` → `clean`
   - OU dans le terminal: `mvn clean`

4. **Exécuter Compile**
   - Double-cliquer sur `Lifecycle` → `compile`
   - OU dans le terminal: `mvn compile`

5. **Relancer l'application**
   - Double-cliquer sur `Plugins` → `javafx` → `javafx:run`
   - OU dans le terminal: `mvn javafx:run`

### Méthode 3: Via Terminal Windows

```cmd
# Arrêter l'application d'abord

# Nettoyer
mvn clean

# Compiler
mvn compile

# Lancer
mvn javafx:run
```

## Vérification des Modifications

### 1. Validation Inline

Après relance, tester:

1. Se connecter en tant que client
2. Aller sur "Activités"
3. Sélectionner une activité
4. Laisser les champs vides
5. Cliquer "Envoyer Demande"

**Résultat attendu:**
- ❌ PAS de popup d'alerte
- ✅ Messages d'erreur sous les champs en rouge
- ✅ Bordures rouges sur les champs invalides
- ✅ Fond rose sur les TextField

### 2. Gestion des Places

Tester:

1. Se connecter en tant que partenaire
2. Aller sur "Participants"
3. Accepter une demande

**Résultat attendu:**
- ✅ Places disponibles diminuent de 1
- ✅ Message: "Places restantes: X"
- ✅ Si places = 0, message "COMPLET"

### 3. Affichage Activités Complètes

Tester:

1. Se connecter en tant que client
2. Aller sur "Activités"

**Résultat attendu:**
- ✅ Activités avec 0 places affichées en rouge
- ✅ Icône 🔴 COMPLET
- ✅ Activités avec 1-3 places en orange
- ✅ Icône ⚠️ avec nombre de places

### 4. Informations Partenaire Simplifiées

Tester:

1. Se connecter en tant que client
2. Sélectionner une activité

**Résultat attendu:**
- ✅ Affichage: "📍 Partenaire: [Nom Entreprise]"
- ✅ Affichage: "📞 Téléphone: [Numéro]"
- ❌ PAS d'affichage de l'email

## Si les Modifications ne Sont Toujours Pas Visibles

### Problème 1: Cache IntelliJ

**Solution:**
1. `File` → `Invalidate Caches...`
2. Cocher "Clear file system cache and Local History"
3. Cliquer "Invalidate and Restart"
4. Attendre le redémarrage d'IntelliJ
5. Rebuild le projet

### Problème 2: Fichiers .class Anciens

**Solution:**
```cmd
# Supprimer le dossier target
rmdir /s /q target

# Recompiler
mvn clean compile

# Relancer
mvn javafx:run
```

### Problème 3: Plusieurs Instances

**Solution:**
1. Fermer TOUTES les fenêtres de l'application
2. Vérifier dans le Gestionnaire des tâches (Ctrl+Shift+Esc)
3. Terminer tous les processus Java
4. Relancer l'application

### Problème 4: Mauvaise Configuration Run

**Solution:**
1. `Run` → `Edit Configurations...`
2. Sélectionner votre configuration
3. Vérifier que "Build" est coché dans "Before launch"
4. Cliquer "OK"
5. Relancer

## Checklist de Vérification

Avant de tester, vérifier que:

- [ ] L'application est arrêtée
- [ ] Le projet est clean (`mvn clean`)
- [ ] Le projet est compilé (`mvn compile`)
- [ ] Aucune erreur de compilation
- [ ] Le dossier `target/classes` contient les nouveaux .class
- [ ] L'application est relancée

## Vérification Rapide des Fichiers

### Vérifier ActivitesClientController.java

Ouvrir le fichier et chercher:
```java
@FXML private Label nomErrorLabel;
@FXML private Label emailErrorLabel;
@FXML private Label telephoneErrorLabel;
@FXML private Label paiementErrorLabel;
```

Si ces lignes sont présentes → ✅ Modifications OK

### Vérifier ActivitesClient.fxml

Ouvrir le fichier et chercher:
```xml
<Label fx:id="nomErrorLabel" style="-fx-text-fill: #C62828; -fx-font-size: 12px;" visible="false" managed="false"/>
```

Si cette ligne est présente → ✅ Modifications OK

### Vérifier ActiviteService.java

Ouvrir le fichier et chercher:
```java
COALESCE(p.nom_entreprise, 'Non disponible') as partenaire_nom
```

Si cette ligne est présente (sans u.nom) → ✅ Modifications OK

## Logs à Vérifier

Après relance, dans la console, vous devriez voir:

```
[INFO] Scanning for projects...
[INFO] Building pi_deve 1.0-SNAPSHOT
[INFO] --- maven-compiler-plugin:3.13.0:compile (default-compile) @ pi_deve ---
[INFO] Recompiling the module because of changed source code.
[INFO] Compiling XX source files
[INFO] BUILD SUCCESS
```

Si vous voyez "BUILD SUCCESS" → ✅ Compilation OK

## En Cas d'Erreur de Compilation

### Erreur: "cannot find symbol nomErrorLabel"

**Cause:** Le FXML n'a pas été mis à jour

**Solution:**
1. Ouvrir `ActivitesClient.fxml`
2. Vérifier que les labels d'erreur sont présents
3. Sauvegarder le fichier
4. Rebuild

### Erreur: "NullPointerException"

**Cause:** Les labels ne sont pas initialisés

**Solution:**
1. Vérifier que `fx:id` correspond au nom dans le contrôleur
2. Vérifier que `@FXML` est présent
3. Rebuild

## Résumé des Étapes

```
1. Arrêter l'application
   ↓
2. mvn clean
   ↓
3. mvn compile
   ↓
4. Vérifier: BUILD SUCCESS
   ↓
5. mvn javafx:run
   ↓
6. Tester les modifications
```

## Support

Si après avoir suivi toutes ces étapes les modifications ne sont toujours pas visibles:

1. Copier les logs de compilation
2. Vérifier qu'il n'y a pas d'erreurs
3. Vérifier que les fichiers modifiés sont bien dans `src/main/java` et `src/main/resources`
4. Redémarrer IntelliJ IDEA
5. Redémarrer l'ordinateur si nécessaire
