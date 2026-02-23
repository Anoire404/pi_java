# 🔐 Guide de Connexion Client

## ✅ Modifications effectuées

### 1. Loginne.java
- ✅ Ajout du rôle "Client" dans la gestion de connexion
- ✅ Méthode `openPageWithUser()` créée pour passer l'utilisateur au dashboard
- ✅ Redirection vers `DashboardClient.fxml` pour les clients

### 2. Système de rôles
```java
if (role.equalsIgnoreCase("Admin")) {
    openPage("/page.fxml");
} else if (role.equalsIgnoreCase("partenaire")) {
    openPage("/Homeemploye.fxml");
} else if (role.equalsIgnoreCase("Client")) {
    openPageWithUser("/DashboardClient.fxml", email);
}
```

## 🎯 Rôles disponibles

### 1. Admin
- **Page** : `/page.fxml`
- **Accès** : Gestion complète de tous les modules
- **Fonctions** : CRUD sur toutes les entités

### 2. Partenaire
- **Page** : `/Homeemploye.fxml`
- **Accès** : Gestion de ses propres données
- **Fonctions** : 
  - Gestion de ses activités
  - Gestion de ses produits
  - Voir ses participants

### 3. Client (NOUVEAU)
- **Page** : `/DashboardClient.fxml`
- **Accès** : Consultation et participation
- **Fonctions** :
  - Catalogue produits
  - Mes commandes
  - Activités (participation)
  - Destinations (consultation)
  - Avis & Commentaires

## 📝 Créer un utilisateur client

### Option 1 : Via SQL
Exécutez le script `CREER_UTILISATEUR_CLIENT.sql` :

```sql
INSERT INTO users (prenom, nom, email, num, role, mdp) 
VALUES ('Ahmed', 'Ben Ali', 'client@test.com', 20123456, 'Client', '123456');
```

### Option 2 : Via l'interface d'inscription
Si vous avez une page d'inscription, assurez-vous que le rôle "Client" est sélectionné par défaut.

### Option 3 : Via l'interface Admin
1. Connectez-vous en tant qu'Admin
2. Allez dans la gestion des utilisateurs
3. Créez un nouvel utilisateur avec le rôle "Client"

## 🧪 Test de connexion

### Test 1 : Connexion Client
1. **Lancez l'application**
2. **Page de connexion** :
   - Email : `client@test.com`
   - Mot de passe : `123456`
3. **Cliquez sur "Se connecter"**
4. **Vérifiez** :
   - ✅ Redirection vers DashboardClient
   - ✅ Message de bienvenue : "Bienvenue, Ahmed Ben Ali"
   - ✅ Menu avec 5 boutons visible
   - ✅ Panier accessible en haut

### Test 2 : Navigation Client
1. **Cliquez sur "🛍️ Catalogue Produits"**
   - Vérifiez que les produits s'affichent
2. **Cliquez sur "🎯 Activités"**
   - Vérifiez que les activités s'affichent
3. **Cliquez sur "🌍 Destinations"**
   - Vérifiez que les destinations s'affichent
4. **Cliquez sur "⭐ Avis & Commentaires"**
   - Vérifiez que les avis s'affichent
5. **Cliquez sur "📋 Mes Commandes"**
   - Vérifiez que l'historique s'affiche

### Test 3 : Vérifier les rôles
```sql
-- Vérifier tous les utilisateurs
SELECT id, prenom, nom, email, role FROM users;

-- Vérifier uniquement les clients
SELECT * FROM users WHERE role = 'Client';
```

## 🐛 Résolution des problèmes

### Problème 1 : "Rôle inconnu"
**Cause** : Le rôle dans la base de données n'est pas exactement "Client"

**Solution** :
```sql
-- Vérifier le rôle exact
SELECT DISTINCT role FROM users;

-- Corriger le rôle si nécessaire
UPDATE users SET role = 'Client' WHERE email = 'client@test.com';
```

### Problème 2 : Page blanche après connexion
**Cause** : Le fichier `DashboardClient.fxml` n'est pas trouvé

**Solution** :
1. Vérifiez que le fichier existe dans `src/main/resources/`
2. Vérifiez le nom exact du fichier (sensible à la casse)
3. Recompilez le projet

### Problème 3 : Erreur "Cannot invoke setUser"
**Cause** : Le contrôleur n'a pas la méthode `setUser()`

**Solution** : Vérifiez que `DashboardClientController.java` a bien la méthode :
```java
public void setUser(user user) {
    this.currentUser = user;
    SessionManager.setCurrentUser(user);
    SessionManager.setCurrentClientId(user.getId());
    welcomeLabel.setText("Bienvenue, " + user.getPrenom() + " " + user.getName());
    showCatalogue();
}
```

## 📊 Structure de la table users

```sql
CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    prenom VARCHAR(100) NOT NULL,
    nom VARCHAR(100) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    num INT,
    role VARCHAR(50) NOT NULL,
    mdp VARCHAR(255) NOT NULL
);
```

## 🔑 Comptes de test

### Admin
- **Email** : admin@test.com
- **Mot de passe** : 123456
- **Accès** : Tous les modules en mode gestion

### Partenaire
- **Email** : partenaire@test.com
- **Mot de passe** : 123456
- **Accès** : Ses propres données uniquement

### Client
- **Email** : client@test.com
- **Mot de passe** : 123456
- **Accès** : Consultation et participation

## 🎯 Flux de connexion

```
┌─────────────────────────────────────────────────────────┐
│                    PAGE DE CONNEXION                     │
│                                                          │
│  Email: [________________]                               │
│  Mot de passe: [________]                                │
│                                                          │
│  [Se connecter]                                          │
└─────────────────────────────────────────────────────────┘
                          │
                          ▼
              Vérification email + mdp
                          │
        ┌─────────────────┼─────────────────┐
        │                 │                 │
        ▼                 ▼                 ▼
    Admin           Partenaire          Client
        │                 │                 │
        ▼                 ▼                 ▼
   page.fxml      Homeemploye.fxml   DashboardClient.fxml
        │                 │                 │
        ▼                 ▼                 ▼
  Gestion tout    Gestion perso    Consultation + Achat
```

## ✅ Checklist

- [ ] Script SQL exécuté
- [ ] Utilisateur client créé
- [ ] Projet recompilé
- [ ] Application relancée
- [ ] Connexion testée
- [ ] Navigation testée
- [ ] Tous les modules accessibles

---

**Le système de connexion supporte maintenant 3 rôles : Admin, Partenaire, et Client !** 🎉
