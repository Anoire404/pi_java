# Test Email d'Acceptation - Guide Rapide

## Problème Actuel
Vous ne recevez pas d'email d'acceptation de demande de participation.

## Cause
D'après les logs :
```
❌ Erreur d'authentification email: Username and Password not accepted
535 5.7.8 https://support.google.com/mail/?p=BadCredentials
```

**Le fichier `email.properties` n'est pas configuré avec de vrais identifiants Gmail.**

## Solution Rapide (3 étapes)

### 1. Générer un mot de passe d'application Gmail

**Allez sur** : https://myaccount.google.com/apppasswords

- Si le lien ne fonctionne pas, activez d'abord l'authentification à 2 facteurs
- Créez un nouveau mot de passe d'application
- Copiez le mot de passe de 16 caractères (exemple : `abcd efgh ijkl mnop`)

### 2. Modifier email.properties

Ouvrez : `src/main/resources/email.properties`

Changez ces lignes :
```properties
mail.from=your.email@gmail.com          ← Mettez votre vrai email Gmail
mail.password=your_app_password_here    ← Mettez le mot de passe d'application (sans espaces)
```

Exemple :
```properties
mail.from=rahmabenali17@gmail.com
mail.password=abcdefghijklmnop
```

### 3. Recompiler et tester

```bash
mvn clean compile
mvn javafx:run
```

## Test Complet

1. **Connectez-vous en tant que client** (email: rahmabenali17@gmail.com)
2. **Faites une demande de participation** à une activité
3. **Déconnectez-vous et connectez-vous en tant que partenaire**
4. **Allez dans "Gestion Activités"**
5. **Cliquez sur "Participants" pour l'activité**
6. **Acceptez la demande**

## Vérification dans les logs

### ✅ Si ça marche :
```
📧 Envoi de l'email d'acceptation à: rahmabenali17@gmail.com
📧 Tentative d'envoi d'email HTML...
   De: votre.email@gmail.com
   À: rahmabenali17@gmail.com
✅ Email HTML envoyé avec succès à: rahmabenali17@gmail.com
```

### ❌ Si ça ne marche pas :
```
⚠️ Configuration email non définie. Veuillez configurer mail.from et mail.password
```
→ Vous n'avez pas modifié `email.properties`

```
❌ Erreur d'authentification email: Username and Password not accepted
```
→ Vous utilisez votre mot de passe Gmail normal au lieu du mot de passe d'application

```
❌ Email du client non disponible, impossible d'envoyer la notification
```
→ L'email du client n'est pas dans la base de données

## Vérifier l'email du client dans la base

Si l'email n'est pas envoyé, vérifiez que l'email du client est bien enregistré :

```sql
SELECT * FROM participation_demande WHERE client_email IS NOT NULL;
SELECT * FROM users WHERE email = 'rahmabenali17@gmail.com';
```

## Alternative : Test sans configuration email

Si vous voulez juste tester l'application sans configurer les emails :
- L'application continuera de fonctionner
- Vous verrez un message : `⚠️ Configuration email non définie`
- Les demandes seront acceptées mais sans notification email

## Résumé des corrections apportées

✅ Validation des adresses email (pas d'envoi si null/vide)
✅ Meilleure gestion des erreurs d'authentification Gmail
✅ Messages d'erreur clairs avec liens d'aide
✅ L'application fonctionne même sans configuration email
✅ Correction des requêtes SQL pour récupérer les emails des partenaires
