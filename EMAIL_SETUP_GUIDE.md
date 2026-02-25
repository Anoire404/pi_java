# Guide de Configuration Email

## Problème Résolu
Les erreurs d'authentification email ont été corrigées avec une meilleure gestion des erreurs et validation des identifiants.

## Configuration Requise

### 1. Configurer Gmail
1. Activez l'authentification à 2 facteurs sur votre compte Gmail
2. Générez un mot de passe d'application : https://support.google.com/accounts/answer/185833
3. Notez votre email et le mot de passe d'application généré

### 2. Modifier email.properties
Éditez le fichier `src/main/resources/email.properties` :

```properties
# Remplacez ces valeurs par vos vraies informations
mail.from=votre.email@gmail.com
mail.password=votre_mot_de_passe_application_16_caracteres
```

### 3. Test
- Si les identifiants ne sont pas configurés, l'application affichera un message d'avertissement
- Les emails ne seront pas envoyés mais l'application continuera de fonctionner
- Une fois configuré correctement, les notifications par email fonctionneront

## Corrections Apportées

### Base de Données
- ✅ Correction des requêtes SQL avec les bons noms de champs (`nom_entreprise`, `responsable_telephone`)
- ✅ Ajout de JOIN avec la table `users` pour récupérer les emails
- ✅ Gestion des erreurs de JOIN avec fallback vers requêtes simples

### Gestion des Emails
- ✅ Validation des adresses email (pas d'envoi si null/vide)
- ✅ Meilleure gestion des erreurs d'authentification
- ✅ Messages d'erreur plus clairs pour la configuration
- ✅ Désactivation du debug par défaut

### Sécurité
- ✅ Vérification des identifiants avant tentative d'envoi
- ✅ Gestion spécifique des erreurs d'authentification Gmail
- ✅ Guide d'aide intégré dans les messages d'erreur

## Utilisation
L'application fonctionne maintenant sans erreurs même si l'email n'est pas configuré. Les notifications seront simplement ignorées avec un message d'avertissement.