# Gestion des Places et Affichage des Activités Complètes

## Fonctionnalités Implémentées

### 1. Affichage Simplifié des Informations Partenaire

Au lieu d'afficher les informations de l'utilisateur (nom, email, téléphone), on affiche maintenant seulement:
- **Nom de l'entreprise** (de la table `partenaire`)
- **Téléphone** (de la table `partenaire`)

**Exemple:**
```
Informations du Partenaire
📍 Partenaire: Rayen Travel Agency
📞 Téléphone: 98765432
```

### 2. Décrémentation Automatique des Places

Quand le partenaire accepte une demande:
- Les places disponibles sont automatiquement décrémentées de 1
- Le système met à jour la base de données
- Le label affiche le nombre de places restantes

**Exemple:**
```
Avant acceptation: Places disponibles: 10
Après acceptation:  Places disponibles: 9
```

### 3. Affichage Visuel selon Disponibilité

#### Activité Complète (0 places)
- **Couleur**: Rouge (#FFEBEE fond, #C62828 texte)
- **Icône**: 🔴
- **Texte**: "COMPLET"
- **Bouton**: Désactivé avec texte "🔴 COMPLET"

**Exemple dans la liste:**
```
🔴 COMPLET - ranim - Zaghouan (2026-02-27)
```

#### Activité Presque Complète (1-3 places)
- **Couleur**: Orange (#FFF3E0 fond, #E65100 texte)
- **Icône**: ⚠️
- **Texte**: Nombre de places + "Dépêchez-vous!"

**Exemple dans la liste:**
```
⚠️ 2 places - ranim - Zaghouan (2026-02-27)
```

#### Activité Disponible (4+ places)
- **Couleur**: Normal
- **Texte**: Standard

**Exemple dans la liste:**
```
ranim - Zaghouan (2026-02-27)
```

## Flux Complet

### Scénario: Acceptation d'une Demande

```
1. Client envoie une demande
   └─ Statut: EN_ATTENTE
   └─ Places disponibles: 10

2. Partenaire accepte la demande
   ├─ Statut demande: ACCEPTEE
   ├─ Places disponibles: 10 → 9
   ├─ Email envoyé au client
   └─ Message: "Places restantes: 9"

3. Si places = 0 après acceptation
   ├─ Message: "⚠️ ATTENTION: Plus de places disponibles!"
   ├─ Activité affichée en rouge
   └─ Bouton "Participer" désactivé pour nouveaux clients
```

### Scénario: Client Consulte une Activité Complète

```
1. Client ouvre "Activités"
   └─ Activité complète affichée en rouge: 🔴 COMPLET

2. Client sélectionne l'activité
   ├─ Places disponibles: 0 - COMPLET (en rouge)
   ├─ Bouton "Participer": Désactivé
   └─ Texte bouton: "🔴 COMPLET"

3. Client ne peut pas envoyer de demande
```

## Interface Utilisateur

### Vue Liste (Client)

```
┌─────────────────────────────────────────────┐
│ Liste des activités                         │
├─────────────────────────────────────────────┤
│ bledna - Zaghouan (2026-02-25)             │ ← Normal
│ go trip - Jendouba (2026-02-26)            │ ← Normal
│ ⚠️ 2 places - kijk - Béja (2026-02-26)     │ ← Orange
│ 🔴 COMPLET - ranim - Zaghouan (2026-02-27) │ ← Rouge
└─────────────────────────────────────────────┘
```

### Vue Détails (Client)

#### Activité Disponible
```
┌─────────────────────────────────────────────┐
│ ranim                                       │
│ Type: Aventure                              │
│ Lieu: Zaghouan                              │
│ Date: 2026-02-27                            │
│ Prix: 20.0 TND                              │
│ Places disponibles: 8 (en vert)            │
├─────────────────────────────────────────────┤
│ Informations du Partenaire                  │
│ 📍 Partenaire: Rayen Travel Agency          │
│ 📞 Téléphone: 98765432                      │
├─────────────────────────────────────────────┤
│ [Envoyer Demande] [Voir Statut]            │
└─────────────────────────────────────────────┘
```

#### Activité Presque Complète
```
┌─────────────────────────────────────────────┐
│ ranim                                       │
│ Places disponibles: 2 - Dépêchez-vous!     │
│ (en orange, gras)                           │
└─────────────────────────────────────────────┘
```

#### Activité Complète
```
┌─────────────────────────────────────────────┐
│ ranim                                       │
│ Places disponibles: 0 - COMPLET            │
│ (en rouge, gras)                            │
├─────────────────────────────────────────────┤
│ [🔴 COMPLET] (bouton désactivé)            │
└─────────────────────────────────────────────┘
```

### Vue Partenaire (Acceptation)

```
┌─────────────────────────────────────────────┐
│ Participants pour: ranim (Places: 10)      │
├─────────────────────────────────────────────┤
│ Nom          Email           Statut         │
│ Kd Neila     kd@email.com    EN_ATTENTE    │
├─────────────────────────────────────────────┤
│ [Accepter] [Refuser]                        │
└─────────────────────────────────────────────┘

Après acceptation:
┌─────────────────────────────────────────────┐
│ ✅ Demande acceptée !                       │
│                                             │
│ Client: Kd Neila                            │
│ Email: kd@email.com                         │
│ Téléphone: 12345678                         │
│                                             │
│ Places restantes: 9                         │
└─────────────────────────────────────────────┘

Si dernière place acceptée:
┌─────────────────────────────────────────────┐
│ ✅ Demande acceptée !                       │
│                                             │
│ Places restantes: 0                         │
│                                             │
│ ⚠️ ATTENTION: Plus de places disponibles!  │
│ Cette activité est maintenant COMPLÈTE.    │
└─────────────────────────────────────────────┘
```

## Code SQL

### Requête Simplifiée (Sans User)

```sql
SELECT a.*, 
    COALESCE(p.nom_entreprise, 'Non disponible') as partenaire_nom,
    COALESCE(p.responsable_telephone, 'Non disponible') as partenaire_telephone
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id
WHERE a.date_activite >= CURDATE()
ORDER BY a.date_activite;
```

### Mise à Jour des Places

```sql
UPDATE activite 
SET places_disponibles = places_disponibles - 1
WHERE id = ?;
```

## Tests

### Test 1: Acceptation Normale

1. Activité avec 10 places
2. Partenaire accepte 1 demande
3. Vérifier: Places = 9
4. Vérifier: Activité toujours normale (pas rouge)

### Test 2: Acceptation jusqu'à Complet

1. Activité avec 2 places
2. Partenaire accepte 1 demande → Places = 1 (orange)
3. Partenaire accepte 1 demande → Places = 0 (rouge)
4. Vérifier: Activité affichée en rouge
5. Vérifier: Bouton "Participer" désactivé

### Test 3: Tentative sur Activité Complète

1. Activité avec 0 places
2. Client essaie d'envoyer une demande
3. Vérifier: Bouton désactivé
4. Vérifier: Message "COMPLET"

### Test 4: Affichage Visuel

1. Créer 3 activités:
   - Activité A: 10 places (normal)
   - Activité B: 2 places (orange)
   - Activité C: 0 places (rouge)
2. Vérifier les couleurs dans la liste
3. Vérifier les icônes (⚠️, 🔴)

## Vérification Base de Données

```sql
-- Vérifier les places disponibles
SELECT 
    id,
    nom,
    nombre_places,
    places_disponibles,
    CASE 
        WHEN places_disponibles = 0 THEN '🔴 COMPLET'
        WHEN places_disponibles <= 3 THEN '⚠️ PRESQUE COMPLET'
        ELSE '✅ DISPONIBLE'
    END as statut
FROM activite
WHERE date_activite >= CURDATE()
ORDER BY places_disponibles;

-- Vérifier les acceptations
SELECT 
    a.nom as activite,
    a.places_disponibles,
    COUNT(pd.id) as demandes_acceptees
FROM activite a
LEFT JOIN participation_demande pd ON a.id = pd.activite_id AND pd.statut = 'ACCEPTEE'
GROUP BY a.id, a.nom, a.places_disponibles
ORDER BY a.places_disponibles;
```

## Avantages

### Pour le Client
- ✅ Voit immédiatement si une activité est complète
- ✅ Avertissement visuel si peu de places
- ✅ Ne peut pas envoyer de demande inutile
- ✅ Interface claire et intuitive

### Pour le Partenaire
- ✅ Gestion automatique des places
- ✅ Alerte quand activité complète
- ✅ Pas de surréservation possible
- ✅ Informations simplifiées (nom entreprise)

### Pour le Système
- ✅ Cohérence des données garantie
- ✅ Pas de places négatives
- ✅ Mise à jour automatique
- ✅ Affichage en temps réel

## Points Importants

1. **Décrémentation Automatique**: Les places sont décrémentées uniquement lors de l'acceptation, pas lors de l'envoi de la demande

2. **Vérification Avant Acceptation**: Le système vérifie qu'il reste des places avant d'accepter

3. **Affichage Dynamique**: Les couleurs changent automatiquement selon le nombre de places

4. **Informations Simplifiées**: Seul le nom de l'entreprise est affiché (pas les infos user)

5. **Sécurité**: Impossible d'accepter une demande si places = 0
