# 🔍 Diagnostic du Problème de Séparation

## 🎯 Objectif
Identifier pourquoi tous les partenaires voient toutes les activités au lieu de voir uniquement les leurs.

## 📋 Étapes de diagnostic

### Étape 1 : Vérifier les logs de la console

Quand vous cliquez sur "Gestion Activités", vous devez voir dans la console :

```
✅ Partenaire ID trouvé: X
🔑 ID Partenaire récupéré de la session: X
🔑 GestionActivitesPartenaire - ID Partenaire défini: X
📋 Chargement des activités pour partenaire ID: X
✅ Y activité(s) chargée(s)
```

**Questions :**
1. Quel est l'ID affiché ? (X = ?)
2. Est-ce que l'ID change quand vous vous connectez avec un autre partenaire ?
3. Combien d'activités sont chargées ? (Y = ?)

### Étape 2 : Vérifier la base de données

Exécutez le script `VERIFIER_STRUCTURE.sql` dans votre base de données.

**Vérifiez :**

1. **La table partenaire existe-t-elle ?**
   ```sql
   SHOW TABLES LIKE 'partenaire';
   ```

2. **Quels sont les partenaires dans la base ?**
   ```sql
   SELECT * FROM partenaire;
   ```
   
   Résultat attendu :
   ```
   id | nom              | email            | telephone
   ---|------------------|------------------|------------------
   1  | Ilef Travel      | ilef@nexora.tn   | +216 20 123 456
   2  | Rahma Adventures | rahma@nexora.tn  | +216 22 456 789
   ```

3. **Quelles activités existent ?**
   ```sql
   SELECT id, nom, partenaire_id FROM activite;
   ```
   
   Résultat attendu :
   ```
   id | nom                    | partenaire_id
   ---|------------------------|---------------
   1  | Randonnée Chambi       | 1
   2  | Musée Bardo            | 1
   3  | Safari Désert          | 2
   4  | Plongée Tabarka        | 2
   ```

4. **Le JOIN fonctionne-t-il ?**
   ```sql
   SELECT a.nom, a.partenaire_id, p.nom as partenaire_nom
   FROM activite a
   LEFT JOIN partenaire p ON a.partenaire_id = p.id;
   ```

### Étape 3 : Vérifier le lien user ↔ partenaire

**Comment est fait le lien entre un utilisateur et un partenaire ?**

Option A : La table `user` a une colonne `partenaire_id`
```sql
SELECT id, email, partenaire_id FROM user WHERE role = 'partenaire';
```

Option B : La table `partenaire` a une colonne `user_id`
```sql
SELECT id, nom, user_id FROM partenaire;
```

Option C : Il y a une table de liaison `user_partenaire`
```sql
SELECT * FROM user_partenaire;
```

### Étape 4 : Tester manuellement la requête

Testez la requête que l'application utilise :

```sql
-- Pour le partenaire ID=1 (Ilef)
SELECT * FROM activite WHERE partenaire_id = 1;

-- Pour le partenaire ID=2 (Rahma)
SELECT * FROM activite WHERE partenaire_id = 2;
```

**Résultat attendu :**
- La première requête doit retourner uniquement les activités d'Ilef
- La deuxième requête doit retourner uniquement les activités de Rahma

## 🐛 Problèmes possibles et solutions

### Problème 1 : L'ID du partenaire est toujours 1

**Symptôme :** Dans la console, vous voyez toujours :
```
🔑 ID Partenaire récupéré de la session: 1
```
même quand vous vous connectez avec différents comptes.

**Cause :** Le `PartenaireService.getByUserId()` ne trouve pas le bon partenaire.

**Solution :**
1. Vérifiez la méthode `getByUserId()` dans `PartenaireService.java`
2. Vérifiez que chaque utilisateur a un `partenaire_id` ou `user_id` correct

### Problème 2 : La table partenaire n'existe pas

**Symptôme :** Erreur SQL "Table 'partenaire' doesn't exist"

**Solution :** Exécutez le script `SCRIPT_SIMPLE_ACTIVITES.sql`

### Problème 3 : Toutes les activités ont partenaire_id = 1

**Symptôme :** Dans la base de données, toutes les activités ont `partenaire_id = 1`

**Solution :** Mettez à jour manuellement les activités :
```sql
-- Attribuer certaines activités à Rahma (ID=2)
UPDATE activite SET partenaire_id = 2 WHERE id IN (3, 4);

-- Attribuer certaines activités à Ahmed (ID=3)
UPDATE activite SET partenaire_id = 3 WHERE id = 5;
```

### Problème 4 : Le SessionManager ne stocke pas l'ID

**Symptôme :** Dans la console, vous voyez :
```
🔑 ID Partenaire récupéré de la session: 0
```

**Solution :**
1. Vérifiez que `DashboardPartenaireController.setUser()` est bien appelé
2. Vérifiez que `SessionManager.setCurrentPartenaireId()` est bien appelé
3. Ajoutez un log dans `SessionManager` :
   ```java
   public static void setCurrentPartenaireId(int partenaireId) {
       System.out.println("💾 SessionManager - Stockage ID Partenaire: " + partenaireId);
       currentPartenaireId = partenaireId;
   }
   ```

## 📝 Checklist de vérification

- [ ] Les logs s'affichent dans la console
- [ ] L'ID du partenaire change selon le compte connecté
- [ ] La table `partenaire` existe et contient des données
- [ ] La table `activite` a des `partenaire_id` différents
- [ ] Le JOIN fonctionne en SQL
- [ ] Le lien user ↔ partenaire est correct
- [ ] La requête manuelle retourne les bonnes activités

## 🚀 Prochaines étapes

Une fois le diagnostic effectué, partagez-moi :
1. Les logs de la console
2. Le résultat de `SELECT * FROM partenaire;`
3. Le résultat de `SELECT id, nom, partenaire_id FROM activite;`
4. Comment est fait le lien entre `user` et `partenaire` dans votre base

Je pourrai alors vous donner la solution exacte ! 🎯
