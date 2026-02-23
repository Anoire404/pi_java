# Guide Auto-Remplissage des Informations

## Vue d'ensemble

Le système remplit automatiquement les informations du partenaire et du participant (client connecté) depuis la base de données. Le message de bienvenue et les informations changent dynamiquement selon le client connecté.

## Principe de Fonctionnement

### Message de Bienvenue Dynamique

Le message "Bienvenue, [Prénom] [Nom]" change automatiquement selon le client connecté:

- **Client 1 connecté**: "Bienvenue, Kd Neila"
- **Client 2 connecté**: "Bienvenue, Ahmed Ben Ali"
- **Client 3 connecté**: "Bienvenue, Fatma Trabelsi"

Ce message est affiché:
1. Dans le Dashboard principal (en haut à droite)
2. Dans la page Activités (en haut à droite)

### Informations de Participation Dynamiques

Les champs du formulaire de participation sont automatiquement remplis avec les informations du client connecté:

**Exemple avec Kd Neila:**
- Votre nom: `Kd Neila`
- Email: `kd.neila@email.com`
- Téléphone: `12345678`

**Exemple avec Ahmed Ben Ali:**
- Votre nom: `Ahmed Ben Ali`
- Email: `ahmed.benali@email.com`
- Téléphone: `98765432`

## Fonctionnalités Implémentées

### 1. Informations Partenaire (Auto-remplies)

Les informations du partenaire sont récupérées automatiquement depuis la base de données via un JOIN entre les tables:
- `activite` → `partenaire` → `user`

**Informations affichées:**
- 📍 **Nom du partenaire**: Nom de l'utilisateur ou nom de l'entreprise
- ✉️ **Email**: Email de contact du partenaire
- 📞 **Téléphone**: Numéro de téléphone du partenaire

**Requête SQL utilisée:**
```sql
SELECT a.*, 
    COALESCE(u.nom, p.nom_entreprise, 'Non disponible') as partenaire_nom,
    COALESCE(u.email, 'Non disponible') as partenaire_email,
    COALESCE(CAST(u.num AS CHAR), p.responsable_telephone, 'Non disponible') as partenaire_telephone
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id
LEFT JOIN user u ON p.user_id = u.id
WHERE a.date_activite >= CURDATE()
```

### 2. Informations Participant (Auto-remplies)

Les informations du client connecté sont récupérées depuis la session et pré-remplies automatiquement:

**Champs pré-remplis:**
- ✅ **Nom complet**: Prénom + Nom de l'utilisateur
- ✅ **Email**: Email de l'utilisateur
- ✅ **Téléphone**: Numéro de téléphone de l'utilisateur

**Caractéristiques:**
- Champs en lecture seule (non modifiables)
- Style visuel différent (fond gris clair)
- Récupération depuis `SessionManager.getCurrentUser()`

### 3. Méthode de Paiement (À choisir)

Seul ce champ reste à remplir par l'utilisateur:

**Options disponibles:**
- Carte Bancaire (par défaut)
- Espèces
- Virement
- Mobile Payment

## Architecture Technique

### Récupération des Informations Partenaire

#### Service: ActiviteService.java
```java
public List<Activite> getAllWithPartenaireInfo() throws SQLException {
    String query = "SELECT a.*, " +
        "COALESCE(u.nom, p.nom_entreprise, 'Non disponible') as partenaire_nom, " +
        "COALESCE(u.email, 'Non disponible') as partenaire_email, " +
        "COALESCE(CAST(u.num AS CHAR), p.responsable_telephone, 'Non disponible') as partenaire_telephone " +
        "FROM activite a " +
        "LEFT JOIN partenaire p ON a.partenaire_id = p.id " +
        "LEFT JOIN user u ON p.user_id = u.id " +
        "WHERE a.date_activite >= CURDATE()";
    // ...
}
```

### Pré-remplissage des Informations Client

#### Contrôleur: ActivitesClientController.java
```java
private void remplirInfosClient() {
    user currentUser = SessionManager.getCurrentUser();
    if (currentUser != null) {
        // Remplir les champs
        String nomComplet = currentUser.getPrenom() + " " + currentUser.getName();
        nomClientField.setText(nomComplet);
        emailClientField.setText(currentUser.getEmail());
        telephoneClientField.setText(String.valueOf(currentUser.getNum()));
        
        // Désactiver l'édition
        nomClientField.setEditable(false);
        emailClientField.setEditable(false);
        telephoneClientField.setEditable(false);
        
        // Style visuel
        nomClientField.setStyle("-fx-background-color: #F3F4F6;");
        emailClientField.setStyle("-fx-background-color: #F3F4F6;");
        telephoneClientField.setStyle("-fx-background-color: #F3F4F6;");
    }
}
```

## Flux d'Utilisation

### 1. Connexion Client
```
Client se connecte → SessionManager stocke l'utilisateur
```

### 2. Consultation des Activités
```
Client ouvre "Activités" → Liste chargée avec infos partenaire
```

### 3. Sélection d'une Activité
```
Client clique sur une activité → Détails affichés:
├── Informations activité
├── Informations partenaire (auto-remplies depuis BD)
└── Formulaire de participation
    ├── Nom (pré-rempli, lecture seule)
    ├── Email (pré-rempli, lecture seule)
    ├── Téléphone (pré-rempli, lecture seule)
    └── Méthode de paiement (à choisir) ✏️
```

### 4. Envoi de la Demande
```
Client choisit méthode de paiement → Clique "Envoyer Demande"
→ Demande créée avec toutes les informations
```

## Interface Utilisateur

### Section Informations Partenaire
```
┌─────────────────────────────────────┐
│ Informations du Partenaire          │
├─────────────────────────────────────┤
│ 📍 Partenaire: Rayen Travel         │
│ ✉️ Email: rayen@travel.com          │
│ 📞 Téléphone: 98765432              │
└─────────────────────────────────────┘
```

### Section Informations Participation
```
┌─────────────────────────────────────┐
│ Informations de participation       │
├─────────────────────────────────────┤
│ ℹ️ Vos informations sont            │
│    automatiquement remplies         │
├─────────────────────────────────────┤
│ Votre nom: (pré-rempli)             │
│ [Kd Neila            ] 🔒           │
├─────────────────────────────────────┤
│ Email: (pré-rempli)                 │
│ [kd@email.com        ] 🔒           │
├─────────────────────────────────────┤
│ Téléphone: (pré-rempli)             │
│ [12345678            ] 🔒           │
├─────────────────────────────────────┤
│ Méthode de paiement: (à choisir) ✏️ │
│ [Carte Bancaire ▼    ]              │
├─────────────────────────────────────┤
│ [Envoyer Demande] [Voir Statut]     │
└─────────────────────────────────────┘
```

## Avantages

### 1. Expérience Utilisateur
- ✅ Gain de temps (pas de saisie manuelle)
- ✅ Moins d'erreurs de saisie
- ✅ Cohérence des données
- ✅ Interface plus simple

### 2. Sécurité
- ✅ Données vérifiées (depuis la session)
- ✅ Pas de modification possible
- ✅ Traçabilité garantie

### 3. Maintenance
- ✅ Données centralisées
- ✅ Mise à jour automatique si profil modifié
- ✅ Moins de code de validation

## Validation

### Champs Pré-remplis
- Pas de validation nécessaire (données de la session)
- Champs en lecture seule

### Méthode de Paiement
- Validation: doit être sélectionnée
- Valeur par défaut: "Carte Bancaire"

## Tests

### Script de Test SQL
Exécuter `TEST_INFOS_PARTENAIRE_CLIENT.sql` pour:
1. Vérifier les activités avec infos partenaire
2. Lister les utilisateurs clients
3. Vérifier les relations partenaire-user
4. Tester la requête de l'application
5. Détecter les partenaires sans utilisateur
6. Afficher les statistiques

### Tests Manuels

#### Test 1: Informations Partenaire
1. Se connecter en tant que client
2. Ouvrir "Activités"
3. Sélectionner une activité
4. Vérifier que les infos partenaire s'affichent:
   - Nom du partenaire
   - Email du partenaire
   - Téléphone du partenaire

#### Test 2: Informations Client Pré-remplies
1. Se connecter en tant que client
2. Ouvrir "Activités"
3. Sélectionner une activité
4. Vérifier que les champs sont pré-remplis:
   - Nom complet
   - Email
   - Téléphone
5. Vérifier que les champs sont en lecture seule
6. Vérifier le style visuel (fond gris)

#### Test 3: Méthode de Paiement
1. Sélectionner une activité
2. Vérifier que la méthode de paiement est modifiable
3. Changer la méthode de paiement
4. Envoyer la demande
5. Vérifier que la bonne méthode est enregistrée

## Dépannage

### Problème: Informations partenaire "Non disponible"

**Causes possibles:**
1. Partenaire n'a pas de `user_id`
2. `user_id` invalide
3. Erreur dans le JOIN

**Solution:**
```sql
-- Vérifier les partenaires sans user
SELECT p.id, p.nom_entreprise, p.user_id
FROM partenaire p
LEFT JOIN user u ON p.user_id = u.id
WHERE u.id IS NULL;

-- Corriger en associant un user
UPDATE partenaire 
SET user_id = [ID_USER_VALIDE]
WHERE id = [ID_PARTENAIRE];
```

### Problème: Champs client vides

**Causes possibles:**
1. Utilisateur non connecté
2. Session expirée
3. `SessionManager.getCurrentUser()` retourne null

**Solution:**
1. Vérifier la connexion
2. Se reconnecter
3. Vérifier que `SessionManager.setCurrentUser()` est appelé au login

### Problème: Champs client modifiables

**Cause:**
- La méthode `remplirInfosClient()` n'est pas appelée

**Solution:**
- Vérifier que `showDetails()` appelle `remplirInfosClient()`
- Vérifier les logs de la console

## Améliorations Futures

### Fonctionnalités Suggérées

1. **Profil Client**
   - Permettre la modification du profil
   - Mise à jour automatique dans les formulaires

2. **Historique**
   - Mémoriser les méthodes de paiement préférées
   - Suggestion automatique

3. **Validation Avancée**
   - Vérifier la validité de l'email
   - Vérifier le format du téléphone

4. **Notifications**
   - Alerter si les informations sont incomplètes
   - Suggérer de compléter le profil

## Support

Pour toute question:
1. Consulter ce guide
2. Exécuter `TEST_INFOS_PARTENAIRE_CLIENT.sql`
3. Vérifier les logs de l'application
4. Contacter le support technique
