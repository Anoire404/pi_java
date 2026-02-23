# 🧪 Test de la Séparation des Partenaires

## ✅ Modifications effectuées

### 1. SessionManager.java (NOUVEAU)
- Classe statique pour stocker la session utilisateur
- Stocke : currentUser, currentPartenaireId, currentClientId

### 2. DashboardPartenaireController.java
- Stocke l'ID du partenaire dans SessionManager
- Affiche des logs pour le débogage

### 3. pageController.java
- Nouvelle méthode `loadPageWithPartenaire()`
- Récupère l'ID du partenaire depuis SessionManager
- Passe l'ID au GestionActivitesPartenaireController

### 4. GestionActivitesPartenaireController.java
- Affiche des logs pour voir l'ID reçu
- Affiche le nombre d'activités chargées

### 5. DashboardClientController.java
- Stocke l'ID du client dans SessionManager

## 🧪 Comment tester

### Test 1 : Vérifier l'ID du partenaire

1. **Lancez l'application**
2. **Connectez-vous avec un compte partenaire** (ex: Ilef)
3. **Regardez la console**, vous devriez voir :
   ```
   ✅ DashboardPartenaire.setUser() - User reçu: ilef@example.com
   ✅ Partenaire ID trouvé: 1
   ```

4. **Cliquez sur "📅 Gestion Activités"**
5. **Regardez la console**, vous devriez voir :
   ```
   🔑 ID Partenaire récupéré de la session: 1
   🔑 GestionActivitesPartenaire - ID Partenaire défini: 1
   📋 Chargement des activités pour partenaire ID: 1
   ✅ X activité(s) chargée(s)
   ```

### Test 2 : Vérifier la séparation

1. **Avec le compte d'Ilef (ID=1)**, ajoutez une activité :
   - Nom: "Activité Ilef"
   - Type: Sport
   - Lieu: Tunis
   - Date: Future
   - Prix: 50
   - Places: 10

2. **Déconnectez-vous**

3. **Connectez-vous avec le compte de Rahma (ID=2)**

4. **Allez dans "Gestion Activités"**

5. **Vérifiez** :
   - ❌ Vous ne devez PAS voir "Activité Ilef"
   - ✅ Vous devez voir uniquement les activités de Rahma

6. **Regardez la console** :
   ```
   ✅ Partenaire ID trouvé: 2
   🔑 ID Partenaire récupéré de la session: 2
   📋 Chargement des activités pour partenaire ID: 2
   ```

### Test 3 : Vérifier la base de données

Exécutez ces requêtes SQL :

```sql
-- Voir toutes les activités avec leur partenaire
SELECT id, nom, type, lieu, partenaire_id FROM activite;

-- Voir les activités d'Ilef (ID=1)
SELECT * FROM activite WHERE partenaire_id = 1;

-- Voir les activités de Rahma (ID=2)
SELECT * FROM activite WHERE partenaire_id = 2;
```

### Test 4 : Vérifier côté client

1. **Déconnectez-vous**
2. **Connectez-vous en tant que client**
3. **Allez dans "🎯 Activités"**
4. **Vérifiez** :
   - ✅ Vous devez voir TOUTES les activités (Ilef + Rahma)
   - ✅ Les informations du partenaire doivent s'afficher

## 🐛 Débogage

### Si vous voyez toujours toutes les activités :

1. **Vérifiez la console** pour voir l'ID du partenaire :
   ```
   🔑 ID Partenaire récupéré de la session: ?
   ```

2. **Si l'ID est 0 ou 1 pour tous les partenaires** :
   - Le problème vient de la table `partenaire`
   - Vérifiez que chaque utilisateur a un `partenaire_id` différent

3. **Vérifiez la table user** :
   ```sql
   SELECT id, email, partenaire_id FROM user WHERE role = 'partenaire';
   ```

4. **Vérifiez la table partenaire** :
   ```sql
   SELECT * FROM partenaire;
   ```

### Si l'ID n'est pas récupéré :

1. **Vérifiez que PartenaireService.getByUserId() fonctionne** :
   ```sql
   SELECT * FROM partenaire WHERE user_id = 1;
   ```

2. **Vérifiez la méthode dans PartenaireService.java**

## 📊 Résultat attendu

### Base de données :
```
Table: activite
┌────┬─────────────────┬──────────────┐
│ id │ nom             │ partenaire_id│
├────┼─────────────────┼──────────────┤
│ 1  │ Activité Ilef 1 │ 1            │
│ 2  │ Activité Ilef 2 │ 1            │
│ 3  │ Activité Rahma 1│ 2            │
│ 4  │ Activité Rahma 2│ 2            │
└────┴─────────────────┴──────────────┘
```

### Ce que voit Ilef (partenaire_id=1) :
```
✅ Activité Ilef 1
✅ Activité Ilef 2
❌ Activité Rahma 1 (invisible)
❌ Activité Rahma 2 (invisible)
```

### Ce que voit Rahma (partenaire_id=2) :
```
❌ Activité Ilef 1 (invisible)
❌ Activité Ilef 2 (invisible)
✅ Activité Rahma 1
✅ Activité Rahma 2
```

### Ce que voit le Client :
```
✅ Activité Ilef 1 (par Ilef Travel)
✅ Activité Ilef 2 (par Ilef Travel)
✅ Activité Rahma 1 (par Rahma Adventures)
✅ Activité Rahma 2 (par Rahma Adventures)
```

## ✅ Checklist

- [ ] SessionManager créé
- [ ] DashboardPartenaireController modifié
- [ ] pageController modifié
- [ ] Logs de débogage ajoutés
- [ ] Projet recompilé
- [ ] Application relancée
- [ ] Test avec Ilef effectué
- [ ] Test avec Rahma effectué
- [ ] Séparation vérifiée
- [ ] Test client effectué

---

**Note** : Si la séparation ne fonctionne toujours pas, partagez les logs de la console pour que je puisse identifier le problème !
