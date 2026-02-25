# Diagnostic Email - Pourquoi je ne reçois pas d'email ?

## Checklist de Diagnostic

### ✓ 1. Configuration email.properties

Ouvrez `src/main/resources/email.properties` et vérifiez :

- [ ] `mail.from` n'est PAS `your.email@gmail.com`
- [ ] `mail.from` est votre vrai email Gmail
- [ ] `mail.password` n'est PAS `your_app_password_here`
- [ ] `mail.password` est un mot de passe d'application de 16 caractères (sans espaces)

### ✓ 2. Mot de passe d'application Gmail

- [ ] Vous avez activé l'authentification à 2 facteurs sur Gmail
- [ ] Vous avez généré un mot de passe d'application (pas votre mot de passe normal)
- [ ] Le mot de passe d'application est copié sans espaces

**Générer un mot de passe d'application** :
1. https://myaccount.google.com/security
2. Activer "Validation en deux étapes"
3. https://myaccount.google.com/apppasswords
4. Créer un nouveau mot de passe pour "Autre application"

### ✓ 3. Email du client dans la base de données

Vérifiez que l'email du client est bien enregistré :

```sql
-- Vérifier l'email de l'utilisateur
SELECT id, email, name FROM users WHERE email = 'rahmabenali17@gmail.com';

-- Vérifier les demandes de participation
SELECT id, client_nom, client_email, statut 
FROM participation_demande 
WHERE client_email = 'rahmabenali17@gmail.com';
```

Si `client_email` est NULL ou vide, c'est le problème !

### ✓ 4. Logs de l'application

Cherchez dans les logs après avoir accepté une demande :

**Bon signe** ✅ :
```
📧 Envoi de l'email d'acceptation à: rahmabenali17@gmail.com
✅ Email HTML envoyé avec succès
```

**Problème de configuration** ⚠️ :
```
⚠️ Configuration email non définie
```
→ Modifiez `email.properties`

**Problème d'authentification** ❌ :
```
❌ Erreur d'authentification email: Username and Password not accepted
```
→ Utilisez un mot de passe d'application, pas votre mot de passe Gmail

**Email client manquant** ❌ :
```
❌ Email du client non disponible, impossible d'envoyer la notification
```
→ L'email n'est pas dans la base de données

### ✓ 5. Recompilation

Après avoir modifié `email.properties` :

```bash
mvn clean compile
mvn javafx:run
```

## Solutions par Problème

### Problème : "Configuration email non définie"

**Cause** : Le fichier `email.properties` n'a pas été modifié

**Solution** :
1. Ouvrez `src/main/resources/email.properties`
2. Remplacez `your.email@gmail.com` par votre vrai email
3. Remplacez `your_app_password_here` par votre mot de passe d'application
4. Recompilez : `mvn clean compile`

### Problème : "Username and Password not accepted"

**Cause** : Vous utilisez votre mot de passe Gmail normal

**Solution** :
1. Allez sur https://myaccount.google.com/apppasswords
2. Générez un nouveau mot de passe d'application
3. Copiez le mot de passe (16 caractères, sans espaces)
4. Mettez-le dans `email.properties` : `mail.password=abcdefghijklmnop`
5. Recompilez

### Problème : "Email du client non disponible"

**Cause** : L'email du client n'est pas enregistré dans la base

**Solution** :
1. Vérifiez la table `users` : l'email doit être présent
2. Vérifiez la table `participation_demande` : `client_email` doit être rempli
3. Si vide, le problème vient de la création de la demande

### Problème : Email envoyé mais non reçu

**Cause** : Email dans spam ou adresse incorrecte

**Solution** :
1. Vérifiez le dossier spam/courrier indésirable
2. Vérifiez que l'adresse email est correcte dans la base
3. Activez le debug : `mail.debug=true` dans `email.properties`
4. Relancez et regardez les logs détaillés

## Test Rapide

Pour tester si la configuration fonctionne :

1. Configurez `email.properties` avec vos vrais identifiants
2. Recompilez : `mvn clean compile`
3. Lancez : `mvn javafx:run`
4. Connectez-vous en tant que partenaire
5. Acceptez une demande de participation
6. Regardez les logs pour voir : `✅ Email HTML envoyé avec succès`

## Besoin d'aide ?

Si après toutes ces vérifications ça ne marche toujours pas :

1. Activez le debug : `mail.debug=true` dans `email.properties`
2. Relancez l'application
3. Copiez tous les logs après avoir accepté une demande
4. Partagez les logs pour diagnostic
