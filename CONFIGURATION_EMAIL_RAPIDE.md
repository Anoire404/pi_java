# Configuration Email Rapide - Résoudre le Problème d'Envoi

## Problème

Les emails ne sont pas envoyés quand le partenaire accepte ou refuse une demande.

## Cause

Le fichier `email.properties` n'est pas configuré ou les identifiants sont incorrects.

## Solution Rapide (Gmail)

### Étape 1: Créer un Mot de Passe d'Application Gmail

1. Aller sur votre compte Gmail
2. Aller dans **Paramètres** → **Sécurité**
3. Activer la **Validation en deux étapes** (si pas déjà fait)
4. Aller dans **Mots de passe des applications**
5. Sélectionner **Autre (nom personnalisé)**
6. Entrer "Application Java Activités"
7. Cliquer sur **Générer**
8. **Copier le mot de passe** (16 caractères sans espaces)

### Étape 2: Configurer le Fichier

Ouvrir `src/main/resources/email.properties` et modifier:

```properties
# Remplacer par VOTRE email Gmail
mail.from=votre.email@gmail.com

# Remplacer par le mot de passe d'application généré
mail.password=abcd efgh ijkl mnop
```

**Exemple:**
```properties
mail.from=rayen.travel@gmail.com
mail.password=xyzw abcd efgh ijkl
```

### Étape 3: Tester

1. Relancer l'application
2. Se connecter en tant que partenaire
3. Aller dans "Participants"
4. Accepter ou refuser une demande
5. Vérifier la console pour les logs
6. Vérifier l'email du client

## Vérification des Logs

Dans la console, vous devriez voir:

```
📧 Envoi de l'email d'acceptation à: client@email.com
DEBUG: JavaMail version 1.6.2
DEBUG: successfully connected to host smtp.gmail.com
DEBUG: 250 2.0.0 OK
✅ Email envoyé avec succès
```

## Problèmes Courants

### Problème 1: "Authentication failed"

**Cause:** Mot de passe incorrect ou validation en 2 étapes non activée

**Solution:**
1. Vérifier que la validation en 2 étapes est activée
2. Générer un nouveau mot de passe d'application
3. Copier-coller exactement (sans espaces)

### Problème 2: "Connection timed out"

**Cause:** Firewall ou antivirus bloque la connexion

**Solution:**
1. Désactiver temporairement l'antivirus
2. Vérifier les paramètres du pare-feu
3. Essayer avec un autre réseau

### Problème 3: "Could not connect to SMTP host"

**Cause:** Port bloqué ou mauvaise configuration

**Solution:**
Essayer le port 465 avec SSL:
```properties
mail.smtp.host=smtp.gmail.com
mail.smtp.port=465
mail.smtp.auth=true
mail.smtp.ssl.enable=true
mail.smtp.starttls.enable=false
```

### Problème 4: Aucun message dans la console

**Cause:** Le fichier `email.properties` n'est pas chargé

**Solution:**
1. Vérifier que le fichier est dans `src/main/resources/`
2. Rebuild le projet (Maven → Clean → Compile)
3. Relancer l'application

## Test Manuel

### Test 1: Vérifier la Configuration

```java
// Dans EmailService.java, ajouter temporairement:
public static void testConfiguration() {
    Properties props = loadProperties();
    System.out.println("Host: " + props.getProperty("mail.smtp.host"));
    System.out.println("Port: " + props.getProperty("mail.smtp.port"));
    System.out.println("From: " + props.getProperty("mail.from"));
    System.out.println("Password: " + (props.getProperty("mail.password") != null ? "***" : "NON CONFIGURÉ"));
}
```

### Test 2: Envoyer un Email de Test

Créer un fichier `TestEmail.java`:

```java
public class TestEmail {
    public static void main(String[] args) {
        try {
            boolean sent = EmailService.sendEmail(
                "votre.email.test@gmail.com",
                "Test Email",
                "Ceci est un test d'envoi d'email."
            );
            
            if (sent) {
                System.out.println("✅ Email envoyé avec succès!");
            } else {
                System.out.println("❌ Échec de l'envoi");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

## Alternative: Utiliser Mailtrap (Pour Tests)

Si Gmail ne fonctionne pas, utiliser Mailtrap pour les tests:

1. Créer un compte sur https://mailtrap.io
2. Copier les identifiants SMTP
3. Modifier `email.properties`:

```properties
mail.smtp.host=smtp.mailtrap.io
mail.smtp.port=2525
mail.smtp.auth=true
mail.smtp.starttls.enable=true
mail.from=test@example.com
mail.password=votre_token_mailtrap
```

## Vérification Finale

### Checklist

- [ ] Fichier `email.properties` existe dans `src/main/resources/`
- [ ] Email Gmail configuré
- [ ] Mot de passe d'application généré et copié
- [ ] Validation en 2 étapes activée sur Gmail
- [ ] Application relancée après configuration
- [ ] Logs visibles dans la console
- [ ] Email reçu par le client

### Test Complet

1. **Créer une demande** (en tant que client)
   - Se connecter comme client
   - Sélectionner une activité
   - Envoyer une demande

2. **Accepter la demande** (en tant que partenaire)
   - Se connecter comme partenaire
   - Aller dans "Participants"
   - Sélectionner la demande
   - Cliquer "Accepter"

3. **Vérifier l'email**
   - Ouvrir l'email du client
   - Vérifier la réception de l'email
   - Vérifier le contenu

**Email attendu:**
```
De: votre.email@gmail.com
À: client@email.com
Sujet: ✅ Votre demande a été acceptée - [Nom Activité]

Bonjour [Nom Client],

Bonne nouvelle ! Votre demande de participation a été acceptée.

Détails de l'activité:
- Activité: [Nom]
- Lieu: [Lieu]
- Date: [Date]
- Prix: [Prix] TND

Vous pouvez maintenant procéder au paiement...
```

## Support

Si le problème persiste:

1. Vérifier les logs complets dans la console
2. Copier les messages d'erreur
3. Vérifier que `EmailService.java` charge bien le fichier
4. Essayer avec un autre email
5. Consulter `GUIDE_CONFIGURATION_EMAIL.md` pour plus de détails

## Résumé

**3 étapes simples:**
1. ✅ Générer un mot de passe d'application Gmail
2. ✅ Configurer `email.properties` avec votre email et mot de passe
3. ✅ Relancer l'application et tester

**Résultat:** Les clients recevront automatiquement un email quand leur demande est acceptée ou refusée!
