# Test Email Simple

## Étapes pour Tester l'Envoi d'Email

### 1. Configuration

Ouvrir `src/main/resources/email.properties` et configurer:

```properties
mail.from=VOTRE_EMAIL@gmail.com
mail.password=VOTRE_MOT_DE_PASSE_APPLICATION
```

**Comment obtenir le mot de passe d'application:**
1. Aller sur https://myaccount.google.com/security
2. Activer "Validation en deux étapes"
3. Aller dans "Mots de passe des applications"
4. Générer un nouveau mot de passe pour "Autre (nom personnalisé)"
5. Copier le mot de passe (16 caractères)

### 2. Vérifier les Logs au Démarrage

Quand vous lancez l'application, vous devriez voir dans la console:

```
✅ Configuration email chargée depuis email.properties
   Host: smtp.gmail.com
   Port: 587
   From: votre.email@gmail.com
   Debug: true
```

Si vous voyez:
```
⚠️ Fichier email.properties non trouvé
```
→ Le fichier n'est pas au bon endroit ou n'a pas été compilé

### 3. Test Complet

#### Scénario de Test:

**A. Créer une Demande (Client)**
1. Se connecter en tant que client (kd.neila@email.com)
2. Aller sur "Activités"
3. Sélectionner une activité
4. Remplir le formulaire (pré-rempli automatiquement)
5. Choisir une méthode de paiement
6. Cliquer "Envoyer Demande"

**B. Accepter la Demande (Partenaire)**
1. Se déconnecter
2. Se connecter en tant que partenaire
3. Aller sur "Participants"
4. Sélectionner l'activité
5. Sélectionner la demande du client
6. Cliquer "Accepter"

**C. Vérifier les Logs**

Dans la console, vous devriez voir:

```
📧 Tentative d'envoi d'email...
   De: votre.email@gmail.com
   À: kd.neila@email.com
   Sujet: ✅ Votre demande a été acceptée - ranim

DEBUG: JavaMail version 1.6.2
DEBUG: successfully connected to host smtp.gmail.com, port: 587
DEBUG: 220 smtp.gmail.com ESMTP
DEBUG: EHLO localhost
DEBUG: 250-smtp.gmail.com at your service
DEBUG: 250-AUTH LOGIN PLAIN
DEBUG: AUTH LOGIN
DEBUG: 334 VXNlcm5hbWU6
DEBUG: 334 UGFzc3dvcmQ6
DEBUG: 235 2.7.0 Accepted
DEBUG: MAIL FROM:<votre.email@gmail.com>
DEBUG: 250 2.1.0 OK
DEBUG: RCPT TO:<kd.neila@email.com>
DEBUG: 250 2.1.5 OK
DEBUG: DATA
DEBUG: 354 Go ahead
DEBUG: 250 2.0.0 OK
✅ Email envoyé avec succès à: kd.neila@email.com
```

**D. Vérifier l'Email**

Le client devrait recevoir un email:

```
De: votre.email@gmail.com
À: kd.neila@email.com
Sujet: ✅ Votre demande a été acceptée - ranim

Bonjour Kd Neila,

Bonne nouvelle ! Votre demande de participation a été ACCEPTÉE.

📋 DÉTAILS DE L'ACTIVITÉ:
- Activité: ranim
- Lieu: Zaghouan
- Date: 2026-02-27
- Prix: 20.0 TND

💳 PROCHAINES ÉTAPES:
1. Connectez-vous à votre compte
2. Allez dans "Activités"
3. Sélectionnez l'activité
4. Cliquez sur "Payer"

📞 CONTACT PARTENAIRE:
- Nom: Rayen Travel
- Email: rayen@travel.com
- Téléphone: 98765432

Merci de votre confiance !

L'équipe NEXORA
```

### 4. Test de Refus

Même processus, mais cliquer "Refuser" au lieu de "Accepter".

Email attendu:

```
Sujet: ❌ Votre demande a été refusée - ranim

Bonjour Kd Neila,

Nous sommes désolés de vous informer que votre demande de participation a été REFUSÉE.

Activité: ranim

Raisons possibles:
- Places complètes
- Critères non remplis
- Activité annulée ou modifiée

Pour plus d'informations, contactez le partenaire:
- Nom: Rayen Travel
- Email: rayen@travel.com
- Téléphone: 98765432

Cordialement,
L'équipe NEXORA
```

## Problèmes Courants

### Erreur: "Authentication failed"

```
❌ Erreur lors de l'envoi de l'email: Authentication failed
```

**Solutions:**
1. Vérifier que le mot de passe d'application est correct
2. Vérifier que la validation en 2 étapes est activée
3. Générer un nouveau mot de passe d'application
4. Copier-coller sans espaces

### Erreur: "Connection timed out"

```
❌ Erreur lors de l'envoi de l'email: Connection timed out
```

**Solutions:**
1. Vérifier la connexion Internet
2. Désactiver temporairement l'antivirus/firewall
3. Essayer avec un autre réseau
4. Essayer le port 465 au lieu de 587

### Erreur: "Could not connect to SMTP host"

```
❌ Erreur lors de l'envoi de l'email: Could not connect to SMTP host
```

**Solutions:**
1. Vérifier que `mail.smtp.host=smtp.gmail.com`
2. Vérifier que `mail.smtp.port=587`
3. Essayer avec SSL (port 465)

### Aucun Log dans la Console

**Cause:** Le fichier properties n'est pas chargé

**Solutions:**
1. Vérifier que le fichier est dans `src/main/resources/email.properties`
2. Rebuild le projet: Maven → Clean → Compile
3. Relancer l'application
4. Vérifier les logs au démarrage

## Configuration Alternative (Port 465 avec SSL)

Si le port 587 ne fonctionne pas, essayer:

```properties
mail.smtp.host=smtp.gmail.com
mail.smtp.port=465
mail.smtp.auth=true
mail.smtp.ssl.enable=true
mail.smtp.starttls.enable=false
mail.from=votre.email@gmail.com
mail.password=votre_mot_de_passe_app
mail.debug=true
```

## Checklist de Vérification

- [ ] Fichier `email.properties` créé dans `src/main/resources/`
- [ ] Email Gmail configuré
- [ ] Mot de passe d'application généré
- [ ] Validation en 2 étapes activée
- [ ] Projet recompilé (Maven Clean + Compile)
- [ ] Application relancée
- [ ] Logs de configuration visibles au démarrage
- [ ] Test d'acceptation effectué
- [ ] Logs d'envoi visibles dans la console
- [ ] Email reçu par le client

## Résultat Attendu

✅ Quand le partenaire accepte/refuse une demande:
1. Un email est automatiquement envoyé au client
2. Les logs confirment l'envoi dans la console
3. Le client reçoit l'email dans sa boîte
4. L'email contient toutes les informations nécessaires

## Support

Si le problème persiste après avoir suivi tous les steps:
1. Copier les logs d'erreur complets
2. Vérifier que JavaMail est dans les dépendances Maven
3. Consulter `CONFIGURATION_EMAIL_RAPIDE.md`
4. Consulter `GUIDE_CONFIGURATION_EMAIL.md`
