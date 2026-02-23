# 🏗️ Architecture du Système d'Activités

## 📊 Vue d'ensemble

```
┌─────────────────────────────────────────────────────────────┐
│                    SYSTÈME D'ACTIVITÉS                       │
└─────────────────────────────────────────────────────────────┘

┌──────────────────────┐              ┌──────────────────────┐
│   ESPACE EMPLOYÉ     │              │    ESPACE CLIENT     │
│    (Partenaire)      │              │                      │
└──────────────────────┘              └──────────────────────┘
         │                                      │
         │                                      │
         ▼                                      ▼
┌──────────────────────┐              ┌──────────────────────┐
│ Gestion Activités    │              │ Voir Activités       │
│ - Ajouter            │              │ - Consulter          │
│ - Modifier           │              │ - Participer         │
│ - Supprimer          │              │ - Payer              │
│ - Voir Participants  │              │                      │
└──────────────────────┘              └──────────────────────┘
         │                                      │
         └──────────────┬───────────────────────┘
                        │
                        ▼
              ┌─────────────────┐
              │  BASE DE DONNÉES │
              │                  │
              │  - activite      │
              │  - participation │
              │  - paiement      │
              └─────────────────┘
```

## 🎯 Flux de travail

### 1️⃣ Partenaire crée une activité

```
Partenaire
    │
    ├─► Remplit le formulaire
    │   ├─ Nom: "Randonnée au Djebel Chambi"
    │   ├─ Type: "Sport"
    │   ├─ Lieu: "Kasserine"
    │   ├─ Date: 15/03/2026
    │   ├─ Prix: 45.00 TND
    │   ├─ Places: 20
    │   └─ Image: [sélection depuis PC]
    │
    ├─► Clique sur "Ajouter"
    │
    └─► Activité enregistrée dans la base de données
```

### 2️⃣ Client voit l'activité et participe

```
Client
    │
    ├─► Accède à "🎯 Activités"
    │
    ├─► Voit la liste des activités disponibles
    │
    ├─► Sélectionne "Randonnée au Djebel Chambi"
    │
    ├─► Voit les détails:
    │   ├─ Image
    │   ├─ Type: Sport
    │   ├─ Lieu: Kasserine
    │   ├─ Date: 15/03/2026
    │   ├─ Prix: 45.00 TND
    │   └─ Places disponibles: 20
    │
    ├─► Remplit ses informations:
    │   ├─ Nom: "Ahmed Ben Ali"
    │   ├─ Email: "ahmed@example.com"
    │   └─ Téléphone: "+216 20 123 456"
    │
    ├─► Clique sur "Envoyer Demande"
    │   └─► Demande enregistrée (statut: EN_ATTENTE)
    │
    ├─► Sélectionne méthode de paiement: "Carte Bancaire"
    │
    ├─► Clique sur "Payer"
    │   ├─► Paiement enregistré
    │   ├─► Référence générée: "REF-ABC12345"
    │   ├─► Statut demande: ACCEPTEE
    │   └─► Places disponibles: 19
    │
    └─► Reçoit confirmation
```

### 3️⃣ Partenaire consulte les participants

```
Partenaire
    │
    ├─► Accède à "Gestion Activités"
    │
    ├─► Sélectionne "Randonnée au Djebel Chambi"
    │
    ├─► Clique sur "Voir les participants"
    │
    └─► Voit la liste:
        ├─ Ahmed Ben Ali
        │  ├─ Email: ahmed@example.com
        │  ├─ Téléphone: +216 20 123 456
        │  ├─ Statut: ACCEPTEE
        │  └─ Paiement: ✅ Effectué
        │
        ├─ Fatma Trabelsi
        │  ├─ Email: fatma@example.com
        │  ├─ Téléphone: +216 22 456 789
        │  ├─ Statut: EN_ATTENTE
        │  └─ Paiement: ❌ Non effectué
        │
        └─ [Actions disponibles]
            ├─ Accepter la demande
            └─ Refuser la demande
```

## 📁 Structure des fichiers

### Entités (Models)
```
src/main/java/com/pi/entities/
├── Activite.java              ← Représente une activité
├── ParticipationDemande.java  ← Représente une demande de participation
└── Paiement.java              ← Représente un paiement
```

### Services (Business Logic)
```
src/main/java/com/pi/entity/
├── ActiviteService.java              ← CRUD pour activités
├── ParticipationDemandeService.java  ← CRUD pour demandes
└── PaiementService.java              ← CRUD pour paiements
```

### Contrôleurs (Controllers)
```
src/main/java/controller/
├── GestionActivitesPartenaireController.java  ← Interface partenaire
├── ActivitesClientController.java             ← Interface client
└── ParticipantsController.java                ← Liste des participants
```

### Vues (FXML)
```
src/main/resources/
├── GestionActivitesPartenaire.fxml  ← Interface partenaire
├── ActivitesClient.fxml             ← Interface client
└── Participants.fxml                ← Liste des participants
```

## 🗄️ Base de données

### Table: activite
```sql
┌────┬─────────────────┬────────┬──────────┬──────────────┬───────┬────────┬────────────────┐
│ id │ nom             │ type   │ lieu     │ date_activite│ prix  │ places │ places_dispo   │
├────┼─────────────────┼────────┼──────────┼──────────────┼───────┼────────┼────────────────┤
│ 1  │ Randonnée...    │ Sport  │ Kasserine│ 2026-03-15   │ 45.00 │ 20     │ 19             │
│ 2  │ Musée Bardo     │ Culture│ Tunis    │ 2026-03-20   │ 15.00 │ 30     │ 30             │
└────┴─────────────────┴────────┴──────────┴──────────────┴───────┴────────┴────────────────┘
```

### Table: participation_demande
```sql
┌────┬─────────────┬───────────┬──────────────────┬─────────────────┬────────────┬────────────┐
│ id │ activite_id │ client_id │ client_nom       │ client_email    │ statut     │ paiement   │
├────┼─────────────┼───────────┼──────────────────┼─────────────────┼────────────┼────────────┤
│ 1  │ 1           │ 5         │ Ahmed Ben Ali    │ ahmed@email.com │ ACCEPTEE   │ true       │
│ 2  │ 1           │ 8         │ Fatma Trabelsi   │ fatma@email.com │ EN_ATTENTE │ false      │
└────┴─────────────┴───────────┴──────────────────┴─────────────────┴────────────┴────────────┘
```

### Table: paiement
```sql
┌────┬────────────┬───────────┬────────┬──────────────────┬──────────┬──────────────┐
│ id │ demande_id │ client_id │ montant│ methode_paiement │ statut   │ reference    │
├────┼────────────┼───────────┼────────┼──────────────────┼──────────┼──────────────┤
│ 1  │ 1          │ 5         │ 45.00  │ Carte Bancaire   │ COMPLETE │ REF-ABC12345 │
└────┴────────────┴───────────┴────────┴──────────────────┴──────────┴──────────────┘
```

## 🔄 Relations entre les tables

```
activite (1) ──────── (N) participation_demande
                              │
                              │ (1)
                              │
                              ▼
                           (1) paiement
```

- Une activité peut avoir plusieurs demandes de participation
- Une demande de participation peut avoir un paiement

## 🎨 Interface Utilisateur

### Interface Partenaire
```
┌─────────────────────────────────────────────────────────────┐
│  Gestion des Activités                                      │
├─────────────────────────┬───────────────────────────────────┤
│ Formulaire              │ Mes Activités                     │
│                         │                                   │
│ Nom: [____________]     │ ┌───────────────────────────────┐ │
│                         │ │ Nom  │ Type │ Lieu │ Date │...│ │
│ Type: [Sport ▼]        │ ├───────────────────────────────┤ │
│                         │ │ Rand...│Sport│Kass..│15/03│..│ │
│ Lieu: [Kasserine ▼]    │ │ Musée..│Cult.│Tunis │20/03│..│ │
│                         │ └───────────────────────────────┘ │
│ Date: [📅 15/03/2026]  │                                   │
│                         │ [Voir les participants]           │
│ Prix: [45.00]          │                                   │
│                         │                                   │
│ Places: [20]           │                                   │
│                         │                                   │
│ Image: [Parcourir...]  │                                   │
│                         │                                   │
│ [Ajouter] [Modifier]   │                                   │
│ [Supprimer]            │                                   │
└─────────────────────────┴───────────────────────────────────┘
```

### Interface Client
```
┌─────────────────────────────────────────────────────────────┐
│  Activités Disponibles                                      │
├─────────────────────────┬───────────────────────────────────┤
│ Liste                   │ Détails                           │
│                         │                                   │
│ • Randonnée Chambi     │ [Image de l'activité]             │
│ • Musée du Bardo       │                                   │
│ • Safari Désert        │ Randonnée au Djebel Chambi        │
│                         │ Type: Sport                       │
│                         │ Lieu: Kasserine                   │
│                         │ Date: 15/03/2026                  │
│                         │ Prix: 45.00 TND                   │
│                         │ Places disponibles: 19            │
│                         │                                   │
│                         │ ─────────────────────────────     │
│                         │ Votre nom: [____________]         │
│                         │ Email: [____________]             │
│                         │ Téléphone: [____________]         │
│                         │ Paiement: [Carte Bancaire ▼]     │
│                         │                                   │
│ [Mes Participations]   │ [Envoyer Demande] [Payer]        │
└─────────────────────────┴───────────────────────────────────┘
```

## ✅ Checklist de mise en place

- [ ] Créer les tables dans la base de données (voir ETAPES_RAPIDES.md)
- [ ] Compiler le projet (Build > Rebuild Project)
- [ ] Tester l'ajout d'une activité (côté partenaire)
- [ ] Tester la participation (côté client)
- [ ] Tester le paiement (côté client)
- [ ] Tester la consultation des participants (côté partenaire)

---

**Note**: Assurez-vous d'avoir créé les tables avant de lancer l'application !
Consultez le fichier `ETAPES_RAPIDES.md` pour les instructions détaillées.
