# 🔄 Appliquer la Suppression en Cascade pour Utilisateur

## Ce que ça fait

Quand tu supprimes un utilisateur qui est partenaire, **tout est supprimé automatiquement**:
- ✅ Le partenaire lié à cet utilisateur
- ✅ Toutes les activités de ce partenaire
- ✅ Toutes les demandes de participation à ces activités
- ✅ Tous les paiements liés à ces demandes

## Comment l'appliquer

### Étape 1: Ouvrir MySQL
```bash
mysql -u root -p pi_dev
```

### Étape 2: Exécuter le script
```sql
source CASCADE_UTILISATEUR_COMPLET.sql
```

OU copier-coller le contenu du fichier `CASCADE_UTILISATEUR_COMPLET.sql` dans MySQL Workbench.

### Étape 3: Vérifier que ça marche

Le script inclut un test automatique qui:
1. Crée un utilisateur test
2. Crée un partenaire pour cet utilisateur
3. Crée des activités, demandes et paiements
4. Supprime l'utilisateur
5. Vérifie que tout a été supprimé automatiquement

Tu verras:
```
✅ CASCADE COMPLÈTE FONCTIONNE! Tout a été supprimé automatiquement
```

## Exemple d'utilisation

Après avoir appliqué le script, tu peux simplement faire:

```sql
-- Supprimer un utilisateur partenaire
DELETE FROM users WHERE id = 123;
```

Et automatiquement:
- Le partenaire avec `user_id = 123` sera supprimé
- Toutes ses activités seront supprimées
- Toutes les demandes de participation seront supprimées
- Tous les paiements seront supprimés

## ⚠️ Important

Cette configuration est **permanente**. Une fois appliquée, chaque fois que tu supprimes un utilisateur partenaire, toutes ses données seront supprimées automatiquement.

## Vérifier la configuration actuelle

```sql
SELECT 
    TABLE_NAME,
    CONSTRAINT_NAME,
    REFERENCED_TABLE_NAME,
    DELETE_RULE
FROM information_schema.REFERENTIAL_CONSTRAINTS
WHERE TABLE_NAME IN ('partenaire', 'activite', 'participation_demande', 'paiement')
ORDER BY TABLE_NAME;
```

Toutes les `DELETE_RULE` doivent être `CASCADE`.
