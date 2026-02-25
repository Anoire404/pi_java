# Configuration Email Terminée ✅

## Ce qui a été fait

✅ Fichier `email.properties` configuré avec :
- Email : rahmabenali17@gmail.com
- Mot de passe d'application : daaxtdckehzwdegk

## Prochaines Étapes

### 1. Recompiler le projet

Ouvrez un terminal et exécutez :

```bash
mvn clean compile
```

### 2. Relancer l'application

```bash
mvn javafx:run
```

### 3. Tester l'envoi d'email

**Scénario de test** :

1. **Connectez-vous en tant que client**
   - Email : rahmabenali17@gmail.com
   - Faites une demande de participation à une activité

2. **Déconnectez-vous et connectez-vous en tant que partenaire**
   - Allez dans "Gestion Activités"
   - Cliquez sur "Participants" pour l'activité
   - Acceptez la demande

3. **Vérifiez les logs**
   
   Vous devriez voir :
   ```
   📧 Envoi de l'email d'acceptation à: rahmabenali17@gmail.com
   📧 Tentative d'envoi d'email HTML...
      De: rahmabenali17@gmail.com
      À: rahmabenali17@gmail.com
   ✅ Email HTML envoyé avec succès à: rahmabenali17@gmail.com
   ```

4. **Vérifiez votre boîte email**
   - Ouvrez Gmail : rahmabenali17@gmail.com
   - Cherchez l'email avec le sujet : "✅ Votre demande a été acceptée - [Nom de l'activité]"
   - Si vous ne le voyez pas, vérifiez le dossier spam

## Que faire si ça ne marche pas ?

### Erreur : "Username and Password not accepted"

Le mot de passe d'application n'est pas correct. Vérifiez :
- Pas d'espaces dans le mot de passe
- Les 16 caractères sont corrects : `daaxtdckehzwdegk`

### Erreur : "Email du client non disponible"

L'email du client n'est pas dans la base de données. Vérifiez :
```sql
SELECT * FROM participation_demande WHERE client_email IS NOT NULL;
```

### Email non reçu mais pas d'erreur

- Vérifiez le dossier spam
- Attendez quelques minutes (délai de livraison)
- Vérifiez que l'adresse email est correcte

## Commandes Rapides

```bash
# Recompiler
mvn clean compile

# Lancer l'application
mvn javafx:run

# Si vous voulez voir plus de détails dans les logs
# Modifiez email.properties : mail.debug=true
```

## Test Réussi ✅

Si vous voyez ce message dans les logs :
```
✅ Email HTML envoyé avec succès à: rahmabenali17@gmail.com
```

Et que vous recevez l'email dans votre boîte Gmail, alors tout fonctionne parfaitement !

## Note de Sécurité

⚠️ **Important** : Ne partagez jamais votre mot de passe d'application publiquement. Si vous devez partager votre code :
1. Créez un fichier `.gitignore` et ajoutez : `src/main/resources/email.properties`
2. Ou utilisez des variables d'environnement pour les identifiants sensibles
