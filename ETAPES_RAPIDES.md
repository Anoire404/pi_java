# 🚀 Étapes Rapides - Résoudre l'erreur "La table n'existe pas"

## ❌ Erreur actuelle
```
Erreur lors du chargement: La table 'java.activite' n'existe pas
```

## ✅ Solution en 3 étapes

### Étape 1 : Ouvrir votre client MySQL

Choisissez l'une de ces options :
- **MySQL Workbench** (recommandé)
- **phpMyAdmin** (si vous utilisez XAMPP/WAMP)
- **Ligne de commande MySQL**
- **HeidiSQL**
- **DBeaver**

### Étape 2 : Sélectionner votre base de données

Dans votre client MySQL, sélectionnez la base de données que vous utilisez dans votre application.

Pour vérifier quelle base de données vous utilisez, regardez dans :
`src/main/java/com/pi/utils/mydatabase.java`

### Étape 3 : Exécuter ce script SQL

Copiez et collez ce code dans votre client MySQL et exécutez-le :

```sql
-- Créer la table activite
CREATE TABLE IF NOT EXISTS activite (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(255) NOT NULL,
    type VARCHAR(100) NOT NULL,
    lieu VARCHAR(100) NOT NULL,
    date_activite DATE NOT NULL,
    images TEXT,
    prix DECIMAL(10, 2) NOT NULL,
    nombre_places INT NOT NULL,
    places_disponibles INT NOT NULL,
    partenaire_id INT NOT NULL DEFAULT 1,
    date_creation DATE NOT NULL
);

-- Créer la table participation_demande
CREATE TABLE IF NOT EXISTS participation_demande (
    id INT PRIMARY KEY AUTO_INCREMENT,
    activite_id INT NOT NULL,
    client_id INT NOT NULL DEFAULT 1,
    client_nom VARCHAR(255) NOT NULL,
    client_email VARCHAR(255) NOT NULL,
    client_telephone VARCHAR(20) NOT NULL,
    statut VARCHAR(50) DEFAULT 'EN_ATTENTE',
    date_demande DATETIME NOT NULL,
    paiement_effectue BOOLEAN DEFAULT FALSE
);

-- Créer la table paiement
CREATE TABLE IF NOT EXISTS paiement (
    id INT PRIMARY KEY AUTO_INCREMENT,
    demande_id INT NOT NULL,
    client_id INT NOT NULL,
    activite_id INT NOT NULL,
    montant DECIMAL(10, 2) NOT NULL,
    methode_paiement VARCHAR(100) NOT NULL,
    statut VARCHAR(50) DEFAULT 'EN_COURS',
    date_paiement DATETIME NOT NULL,
    reference_transaction VARCHAR(100)
);

-- Vérifier que les tables sont créées
SHOW TABLES;
```

### Étape 4 : Vérifier la création

Après avoir exécuté le script, vous devriez voir :
```
activite
participation_demande
paiement
```

### Étape 5 : Ajouter une activité de test (optionnel)

```sql
INSERT INTO activite (nom, type, lieu, date_activite, images, prix, nombre_places, places_disponibles, partenaire_id, date_creation)
VALUES ('Test Activité', 'Sport', 'Tunis', '2026-03-15', '', 50.00, 20, 20, 1, CURDATE());
```

### Étape 6 : Relancer l'application

1. Fermez l'application JavaFX
2. Relancez-la
3. Cliquez sur "📅 Gestion Activités"
4. L'interface devrait maintenant s'afficher correctement !

---

## 📋 Fonctionnalités disponibles après création des tables

### Pour l'Employé/Partenaire :
1. ✅ **Ajouter une activité**
   - Remplir le formulaire (nom, type, lieu, date, prix, places, image)
   - Cliquer sur "Ajouter"

2. ✅ **Modifier une activité**
   - Sélectionner une activité dans le tableau
   - Modifier les champs
   - Cliquer sur "Modifier"

3. ✅ **Supprimer une activité**
   - Sélectionner une activité
   - Cliquer sur "Supprimer"

4. ✅ **Voir les participants**
   - Sélectionner une activité
   - Cliquer sur "Voir les participants"
   - Voir la liste des clients avec : nom, email, téléphone, statut, paiement

### Pour le Client :
1. ✅ **Voir les activités disponibles**
   - Cliquer sur "🎯 Activités" dans le menu

2. ✅ **Envoyer une demande de participation**
   - Sélectionner une activité
   - Remplir nom, email, téléphone
   - Cliquer sur "Envoyer Demande"

3. ✅ **Effectuer le paiement**
   - Après avoir envoyé la demande
   - Sélectionner la méthode de paiement
   - Cliquer sur "Payer"

---

## 🆘 Besoin d'aide ?

### Si vous utilisez MySQL Workbench :
1. Ouvrez MySQL Workbench
2. Connectez-vous à votre serveur
3. Cliquez sur votre base de données dans le panneau de gauche
4. Cliquez sur l'icône SQL (éclair) dans la barre d'outils
5. Collez le script SQL
6. Cliquez sur l'icône d'exécution (éclair)

### Si vous utilisez phpMyAdmin :
1. Ouvrez phpMyAdmin (http://localhost/phpmyadmin)
2. Sélectionnez votre base de données dans le menu de gauche
3. Cliquez sur l'onglet "SQL"
4. Collez le script SQL
5. Cliquez sur "Exécuter"

### Si vous utilisez la ligne de commande :
```bash
mysql -u votre_utilisateur -p
```
Puis :
```sql
USE votre_base_de_donnees;
-- Collez le script SQL ici
```

---

## 📊 Structure des tables créées

### Table `activite`
Stocke toutes les activités créées par les partenaires
- id, nom, type, lieu, date, prix, places, etc.

### Table `participation_demande`
Stocke les demandes de participation des clients
- id, activite_id, client_nom, client_email, client_telephone, statut, paiement

### Table `paiement`
Stocke les paiements effectués
- id, demande_id, montant, methode_paiement, statut, reference

---

C'est tout ! Une fois les tables créées, votre application fonctionnera parfaitement. 🎉
