# Configuration Email - Étapes Détaillées

## Pourquoi vous ne recevez pas d'email ?

L'erreur dans les logs montre :
```
❌ Erreur d'authentification email: Username and Password not accepted
⚠️ Configuration email non définie
```

## Solution : Configurer vos identifiants Gmail

### Étape 1 : Générer un mot de passe d'application Gmail

1. **Connectez-vous à votre compte Gmail** (celui que vous voulez utiliser pour envoyer les emails)

2. **Activez l'authentification à 2 facteurs** (si ce n'est pas déjà fait) :
   - Allez sur https://myaccount.google.com/security
   - Cliquez sur "Validation en deux étapes"
   - Suivez les instructions

3. **Générez un mot de passe d'application** :
   - Allez sur https://myaccount.google.com/apppasswords
   - Sélectionnez "Autre (nom personnalisé)"
   - Tapez "JavaFX App" ou "Application PI"
   - Cliquez sur "Générer"
   - **COPIEZ le mot de passe de 16 caractères** (exemple : `abcd efgh ijkl mnop`)

### Étape 2 : Modifier le fichier email.properties

Ouvrez le fichier : `src/main/resources/email.properties`

Remplacez ces deux lignes :
```properties
mail.from=your.email@gmail.com
mail.password=your_app_password_here
```

Par vos vraies informations :
```properties
mail.from=votre.vrai.email@gmail.com
mail.password=abcdefghijklmnop
```

**IMPORTANT** : 
- Utilisez le mot de passe d'application (16 caractères), PAS votre mot de passe Gmail normal
- Enlevez les espaces du mot de passe d'application

### Étape 3 : Recompiler et tester

1. **Recompilez le projet** :
   ```bash
   mvn clean compile
   ```

2. **Relancez l'application** :
   ```bash
   mvn javafx:run
   ```

3. **Testez l'envoi d'email** :
   - Connectez-vous en tant que partenaire
   - Acceptez une demande de participation
   - Vérifiez les logs pour voir : `✅ Email envoyé avec succès`

## Vérification

Dans les logs, vous devriez voir :
```
📧 Tentative d'envoi d'email HTML...
   De: votre.email@gmail.com
   À: client@example.com
✅ Email HTML envoyé avec succès à: client@example.com
```

Au lieu de :
```
⚠️ Configuration email non définie
❌ Erreur d'authentification email
```

## Alternative : Désactiver temporairement les emails

Si vous voulez tester l'application sans configurer les emails, l'application continuera de fonctionner. Les emails ne seront simplement pas envoyés, mais vous verrez un message d'avertissement dans les logs.

## Problèmes courants

### "Username and Password not accepted"
- Vous utilisez votre mot de passe Gmail normal au lieu du mot de passe d'application
- L'authentification à 2 facteurs n'est pas activée
- Le mot de passe d'application contient des espaces

### "Configuration email non définie"
- Vous n'avez pas modifié le fichier `email.properties`
- Les valeurs sont toujours `your.email@gmail.com` et `your_app_password_here`

### Email non reçu mais pas d'erreur
- Vérifiez le dossier spam/courrier indésirable
- Vérifiez que l'adresse email du client est correcte dans la base de données
- Activez le debug : `mail.debug=true` dans `email.properties`
