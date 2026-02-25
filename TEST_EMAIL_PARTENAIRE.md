# 🧪 Test Email Partenaire - Nouvelle Demande

## 📋 Objectif
Vérifier que le partenaire reçoit bien un email quand un client envoie une demande de participation.

---

## ✅ Prérequis

### 1. Configuration Email
- ✅ Fichier `src/main/resources/email.properties` configuré
- ✅ Email: rahmabenali17@gmail.com
- ✅ Mot de passe d'application configuré

### 2. Base de Données
Vérifier que les tables sont correctement liées:

```sql
-- Vérifier la structure de la table partenaire
DESCRIBE partenaire;
-- Doit avoir: id, user_id, nom_entreprise, responsable_telephone

-- Vérifier la structure de la table users
DESCRIBE users;
-- Doit avoir: id, email, name, prenom

-- Vérifier la structure de la table activite
DESCRIBE activite;
-- Doit avoir: id, partenaire_id, nom, type, lieu, date_activite, prix

-- Tester le JOIN pour récupérer l'email du partenaire
SELECT 
    a.id,
    a.nom as activite_nom,
    p.nom_entreprise as partenaire_nom,
    u.email as partenaire_email,
    p.responsable_telephone as partenaire_tel
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id
LEFT JOIN users u ON p.user_id = u.id
WHERE a.date_activite >= CURDATE()
LIMIT 5;
```

**IMPORTANT**: Si la colonne `partenaire_email` est vide ou NULL, c'est que:
- Le `user_id` dans la table `partenaire` est NULL ou incorrect
- L'email dans la table `users` est vide
- Le JOIN ne fonctionne pas correctement

---

## 🔍 Diagnostic Rapide

### Étape 1: Vérifier les Logs
Quand un client envoie une demande, cherchez dans les logs:

```
📧 Envoi de l'email au partenaire: [email]
```

**Si vous voyez:**
- `📧 Envoi de l'email au partenaire: null` → Email non récupéré
- `📧 Envoi de l'email au partenaire: ` (vide) → Email vide
- `❌ Email du partenaire non disponible` → Email NULL ou vide

### Étape 2: Vérifier la Requête SQL
Ajoutez des logs dans `ActiviteService.getAllWithPartenaireInfo()`:

```java
System.out.println("🔍 Requête SQL: " + query);
// Après le mapResultSetToActivite
System.out.println("📧 Email récupéré: " + activite.getPartenaireEmail());
```

---

## 🧪 Procédure de Test

### Test 1: Vérification Base de Données

```sql
-- 1. Vérifier qu'un partenaire a un user_id valide
SELECT id, user_id, nom_entreprise FROM partenaire LIMIT 5;

-- 2. Vérifier que les users ont des emails
SELECT id, email, name FROM users WHERE id IN (
    SELECT user_id FROM partenaire WHERE user_id IS NOT NULL
);

-- 3. Tester le JOIN complet
SELECT 
    a.id as activite_id,
    a.nom as activite_nom,
    p.id as partenaire_id,
    p.nom_entreprise,
    p.user_id,
    u.id as user_id,
    u.email as partenaire_email
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id
LEFT JOIN users u ON p.user_id = u.id
WHERE a.id = 1;  -- Remplacer par un ID d'activité existant
```

### Test 2: Test dans l'Application

1. **Compiler le projet:**
```bash
mvn clean compile
```

2. **Lancer l'application:**
```bash
mvn javafx:run
```

3. **Se connecter en tant que client**

4. **Sélectionner une activité**

5. **Envoyer une demande de participation**

6. **Vérifier les logs dans la console:**
```
📧 Envoi de l'email au partenaire: [email_du_partenaire]
✅ Email envoyé au partenaire avec succès
```

7. **Vérifier la boîte email du partenaire**

---

## 🔧 Solutions aux Problèmes Courants

### Problème 1: Email du partenaire NULL

**Cause**: Le `user_id` dans la table `partenaire` est NULL

**Solution**:
```sql
-- Mettre à jour le user_id pour un partenaire
UPDATE partenaire 
SET user_id = (SELECT id FROM users WHERE email = 'email_partenaire@example.com')
WHERE id = 1;  -- ID du partenaire
```

### Problème 2: Email vide dans la table users

**Cause**: L'email n'a pas été renseigné lors de la création du compte

**Solution**:
```sql
-- Mettre à jour l'email d'un utilisateur
UPDATE users 
SET email = 'partenaire@example.com'
WHERE id = 1;  -- ID de l'utilisateur
```

### Problème 3: Le JOIN ne retourne rien

**Cause**: Les clés étrangères ne correspondent pas

**Solution**:
```sql
-- Vérifier les correspondances
SELECT 
    p.id as partenaire_id,
    p.user_id,
    u.id as user_id_exists,
    u.email
FROM partenaire p
LEFT JOIN users u ON p.user_id = u.id
WHERE p.id = 1;  -- ID du partenaire

-- Si user_id_exists est NULL, le user_id est incorrect
```

### Problème 4: L'email n'est pas envoyé

**Vérifications**:
1. ✅ Configuration email correcte dans `email.properties`
2. ✅ Mot de passe d'application Gmail valide
3. ✅ Connexion internet active
4. ✅ Email du partenaire valide (format correct)

---

## 📊 Résultats Attendus

### Logs Console (Succès)
```
📧 Tentative d'envoi d'email HTML...
   De: Nexora <rahmabenali17@gmail.com>
   À: partenaire@example.com
✅ Email HTML envoyé avec succès à: partenaire@example.com
✅ Email envoyé au partenaire avec succès
```

### Email Reçu par le Partenaire
```
De: Nexora <rahmabenali17@gmail.com>
À: partenaire@example.com
Sujet: 🔔 Nouvelle demande de participation - [Nom Activité]

Bonjour [Nom Partenaire],

Vous avez reçu une NOUVELLE DEMANDE de participation !

📋 DÉTAILS DE LA DEMANDE
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Client: [Nom Client]
Email: [Email Client]
Téléphone: [Téléphone Client]

Activité: [Nom Activité]
Lieu: [Lieu]
Date: [Date]

⚡ ACTION REQUISE
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
1. Connectez-vous à votre espace partenaire
2. Allez dans 'Gestion des Activités'
3. Cliquez sur 'Voir les participants'
4. Acceptez ou refusez la demande

⏰ Le client attend votre réponse !

Cordialement,
L'équipe NEXORA
```

---

## 🐛 Debugging Avancé

### Ajouter des Logs Détaillés

Dans `ActiviteService.getAllWithPartenaireInfo()`:
```java
System.out.println("🔍 Exécution de getAllWithPartenaireInfo()");
System.out.println("📝 Requête SQL: " + query);

while (rs.next()) {
    Activite act = mapResultSetToActivite(rs);
    System.out.println("✅ Activité: " + act.getNom());
    System.out.println("   Partenaire: " + act.getPartenaireNom());
    System.out.println("   Email: " + act.getPartenaireEmail());
    System.out.println("   Téléphone: " + act.getPartenaireTelephone());
    activites.add(act);
}
```

Dans `ActivitesClientController.envoyerDemande()`:
```java
System.out.println("🔍 Activité sélectionnée: " + selectedActivite.getNom());
System.out.println("   Partenaire ID: " + selectedActivite.getPartenaireId());
System.out.println("   Partenaire Nom: " + selectedActivite.getPartenaireNom());
System.out.println("   Partenaire Email: " + selectedActivite.getPartenaireEmail());
System.out.println("   Partenaire Tel: " + selectedActivite.getPartenaireTelephone());
```

---

## ✅ Checklist de Validation

- [ ] La requête SQL avec JOIN fonctionne dans MySQL
- [ ] L'email du partenaire est récupéré (non NULL)
- [ ] Les logs montrent l'email du partenaire
- [ ] L'email est envoyé sans erreur
- [ ] Le partenaire reçoit l'email dans sa boîte
- [ ] L'email contient toutes les informations correctes

---

## 📝 Notes Importantes

1. **Thread séparé**: L'envoi d'email se fait dans un thread séparé pour ne pas bloquer l'interface
2. **Fallback**: Si l'envoi HTML échoue, le système essaie en texte simple
3. **Validation**: L'email du partenaire est vérifié avant l'envoi
4. **Logs**: Tous les événements sont loggés pour faciliter le debugging

---

## 🔄 Modifications Apportées

### Fichier: `ActiviteService.java`
```java
// AVANT (sans email)
String query = "SELECT a.*, " +
              "COALESCE(p.nom_entreprise, 'Non disponible') as partenaire_nom, " +
              "COALESCE(p.responsable_telephone, 'Non disponible') as partenaire_telephone " +
              "FROM activite a " +
              "LEFT JOIN partenaire p ON a.partenaire_id = p.id " +
              "WHERE a.date_activite >= CURDATE()";

// APRÈS (avec email)
String query = "SELECT a.*, " +
              "COALESCE(p.nom_entreprise, 'Non disponible') as partenaire_nom, " +
              "COALESCE(u.email, '') as partenaire_email, " +
              "COALESCE(p.responsable_telephone, 'Non disponible') as partenaire_telephone " +
              "FROM activite a " +
              "LEFT JOIN partenaire p ON a.partenaire_id = p.id " +
              "LEFT JOIN users u ON p.user_id = u.id " +
              "WHERE a.date_activite >= CURDATE()";
```

---

## 🎯 Résultat Final

Quand un client envoie une demande de participation:
1. ✅ La demande est enregistrée dans la base de données
2. ✅ L'email du partenaire est récupéré via JOIN
3. ✅ Un email HTML est envoyé au partenaire
4. ✅ Le partenaire reçoit une notification avec les détails
5. ✅ Le client voit un message de succès

Le système de mailing entre client et partenaire est maintenant fonctionnel! 🎉
