# 📧 Guide de Configuration - Envoi d'Emails Automatiques

## 🎯 Fonctionnalité

Le système envoie automatiquement des emails aux clients quand le partenaire:
- ✅ **Accepte** une demande de participation
- ❌ **Refuse** une demande de participation

## 📋 Configuration Requise

### 1. Dépendance Maven

La dépendance JavaMail a été ajoutée dans `pom.xml`:

```xml
<dependency>
    <groupId>com.sun.mail</groupId>
    <artifactId>javax.mail</artifactId>
    <version>1.6.2</version>
</dependency>
```

### 2. Configuration du Compte Email

Ouvrez le fichier `src/main/java/com/pi/utils/EmailService.java` et modifiez:

```java
private static final String EMAIL_FROM = "votre.email@gmail.com";
private static final String EMAIL_PASSWORD = "votre_mot_de_passe_app";
```

## 🔐 Configuration Gmail (Recommandé)

### Option 1: Utiliser un Mot de Passe d'Application (Recommandé)

1. **Activer la validation en 2 étapes** sur votre compte Gmail:
   - Allez sur https://myaccount.google.com/security
   - Cliquez sur "Validation en 2 étapes"
   - Suivez les instructions pour l'activer

2. **Créer un mot de passe d'application**:
   - Allez sur https://myaccount.google.com/apppasswords
   - Sélectionnez "Autre (nom personnalisé)"
   - Entrez "NEXORA App" comme nom
   - Cliquez sur "Générer"
   - Copiez le mot de passe de 16 caractères généré

3. **Configurer EmailService.java**:
   ```java
   private static final String EMAIL_FROM = "votre.email@gmail.com";
   private static final String EMAIL_PASSWORD = "xxxx xxxx xxxx xxxx"; // Mot de passe d'application
   ```

### Option 2: Autoriser les Applications Moins Sécurisées (Non Recommandé)

⚠️ Cette option est moins sécurisée et peut ne plus fonctionner avec Gmail.

1. Allez sur https://myaccount.google.com/lesssecureapps
2. Activez "Autoriser les applications moins sécurisées"

## 📧 Autres Fournisseurs d'Email

### Outlook/Hotmail

```java
private static final String SMTP_HOST = "smtp-mail.outlook.com";
private static final String SMTP_PORT = "587";
private static final String EMAIL_FROM = "votre.email@outlook.com";
private static final String EMAIL_PASSWORD = "votre_mot_de_passe";
```

### Yahoo Mail

```java
private static final String SMTP_HOST = "smtp.mail.yahoo.com";
private static final String SMTP_PORT = "587";
private static final String EMAIL_FROM = "votre.email@yahoo.com";
private static final String EMAIL_PASSWORD = "votre_mot_de_passe_app";
```

### Serveur SMTP Personnalisé

```java
private static final String SMTP_HOST = "smtp.votre-domaine.com";
private static final String SMTP_PORT = "587"; // ou 465 pour SSL
private static final String EMAIL_FROM = "noreply@votre-domaine.com";
private static final String EMAIL_PASSWORD = "votre_mot_de_passe";
```

## 📨 Contenu des Emails

### Email d'Acceptation ✅

**Sujet**: `✅ Votre demande a été acceptée - [Nom de l'activité]`

**Contenu**:
```
Bonjour [Nom du client],

Bonne nouvelle ! Votre demande de participation a été ACCEPTÉE.

📋 DÉTAILS DE L'ACTIVITÉ:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
• Activité: [Nom]
• Lieu: [Lieu]
• Date: [Date]
• Prix: [Prix] TND

👤 INFORMATIONS DU PARTENAIRE:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
• Nom: [Nom du partenaire]
• Email: [Email]
• Téléphone: [Téléphone]

💳 PROCHAINES ÉTAPES:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
1. Connectez-vous à votre compte
2. Allez dans la section 'Activités'
3. Sélectionnez l'activité
4. Cliquez sur 'Voir Statut' pour confirmer
5. Cliquez sur 'Payer' pour finaliser

⚠️ IMPORTANT:
Veuillez effectuer le paiement dans les 48 heures.

Cordialement,
L'équipe NEXORA
```

### Email de Refus ❌

**Sujet**: `❌ Votre demande a été refusée - [Nom de l'activité]`

**Contenu**:
```
Bonjour [Nom du client],

Nous sommes désolés de vous informer que votre demande 
de participation a été REFUSÉE.

📋 DÉTAILS:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
• Activité: [Nom]
• Partenaire: [Nom du partenaire]

❓ RAISONS POSSIBLES:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
• Places complètes
• Critères de participation non remplis
• Activité annulée ou reportée

💡 QUE FAIRE MAINTENANT?
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
• Contactez le partenaire:
  📧 Email: [Email]
  📞 Téléphone: [Téléphone]
• Consultez d'autres activités disponibles

Cordialement,
L'équipe NEXORA
```

## 🧪 Test du Système

### Test 1: Email d'Acceptation

```
1. Compiler le projet: mvn clean compile
2. Lancer l'application: mvn javafx:run
3. Se connecter comme client
4. Envoyer une demande de participation
5. Se connecter comme partenaire
6. Accepter la demande
7. Vérifier la console pour: "✅ Email envoyé avec succès à: ..."
8. Vérifier la boîte email du client
```

### Test 2: Email de Refus

```
1. Se connecter comme client
2. Envoyer une demande de participation
3. Se connecter comme partenaire
4. Refuser la demande
5. Vérifier la console pour: "✅ Email envoyé avec succès à: ..."
6. Vérifier la boîte email du client
```

## 🐛 Dépannage

### Problème: "Authentication failed"

**Cause**: Identifiants incorrects ou mot de passe d'application non configuré

**Solution**:
1. Vérifier que l'email et le mot de passe sont corrects
2. Utiliser un mot de passe d'application Gmail
3. Vérifier que la validation en 2 étapes est activée

### Problème: "Connection timed out"

**Cause**: Port SMTP bloqué ou configuration réseau

**Solution**:
1. Vérifier que le port 587 n'est pas bloqué par le firewall
2. Essayer le port 465 avec SSL:
   ```java
   props.put("mail.smtp.port", "465");
   props.put("mail.smtp.ssl.enable", "true");
   ```

### Problème: Email non reçu

**Cause**: Email dans les spams ou adresse incorrecte

**Solution**:
1. Vérifier le dossier spam/courrier indésirable
2. Vérifier que l'adresse email du client est correcte
3. Vérifier les logs console pour les erreurs

### Problème: "javax.mail.MessagingException"

**Cause**: Dépendance JavaMail manquante

**Solution**:
```bash
mvn clean install
```

## 📊 Logs de Débogage

### Logs attendus lors de l'envoi:

```
📧 Envoi de l'email d'acceptation à: client@example.com
✅ Email envoyé avec succès à: client@example.com
```

### Logs en cas d'erreur:

```
📧 Envoi de l'email d'acceptation à: client@example.com
❌ Erreur lors de l'envoi de l'email: Authentication failed
```

## 🔒 Sécurité

### Bonnes Pratiques:

1. **Ne jamais commiter les identifiants** dans Git
2. Utiliser des variables d'environnement:
   ```java
   private static final String EMAIL_FROM = System.getenv("EMAIL_FROM");
   private static final String EMAIL_PASSWORD = System.getenv("EMAIL_PASSWORD");
   ```

3. Utiliser un fichier de configuration externe:
   ```java
   Properties emailProps = new Properties();
   emailProps.load(new FileInputStream("config/email.properties"));
   ```

4. Utiliser un mot de passe d'application dédié

## 🎨 Personnalisation

### Modifier le Template HTML:

Éditez la méthode `createAcceptanceEmailHtml()` dans `EmailService.java`:

```java
public static String createAcceptanceEmailHtml(...) {
    return String.format(
        "<!DOCTYPE html>" +
        "<html>" +
        // Votre HTML personnalisé ici
        "</html>",
        // Variables
    );
}
```

### Ajouter un Logo:

```html
<img src='https://votre-domaine.com/logo.png' 
     alt='Logo' 
     style='width: 150px; margin: 20px auto; display: block;'>
```

### Changer les Couleurs:

```html
<!-- Vert pour acceptation -->
<div style='background-color: #4CAF50; color: white;'>

<!-- Rouge pour refus -->
<div style='background-color: #f44336; color: white;'>
```

## 📞 Support

Si vous avez des problèmes:
1. Vérifier les logs console
2. Tester avec un compte Gmail personnel
3. Vérifier que JavaMail est bien installé: `mvn dependency:tree | grep javax.mail`
4. Consulter la documentation JavaMail: https://javaee.github.io/javamail/

## ✅ Checklist de Configuration

- [ ] Dépendance JavaMail ajoutée dans pom.xml
- [ ] Compte email configuré (Gmail recommandé)
- [ ] Validation en 2 étapes activée (Gmail)
- [ ] Mot de passe d'application généré (Gmail)
- [ ] EMAIL_FROM et EMAIL_PASSWORD configurés dans EmailService.java
- [ ] Projet recompilé: `mvn clean compile`
- [ ] Test d'envoi effectué
- [ ] Email reçu dans la boîte du client
- [ ] Email non dans les spams

## 🚀 Fonctionnalités Avancées (Optionnel)

### 1. File d'Attente d'Emails

Pour éviter de bloquer l'interface, les emails sont envoyés dans un thread séparé.

### 2. Retry Automatique

Ajouter une logique de retry en cas d'échec:

```java
int maxRetries = 3;
for (int i = 0; i < maxRetries; i++) {
    if (EmailService.sendEmail(...)) {
        break;
    }
    Thread.sleep(5000); // Attendre 5 secondes
}
```

### 3. Historique des Emails

Créer une table `email_log` pour suivre les emails envoyés:

```sql
CREATE TABLE email_log (
    id INT PRIMARY KEY AUTO_INCREMENT,
    recipient VARCHAR(255),
    subject VARCHAR(500),
    status VARCHAR(50),
    sent_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```
