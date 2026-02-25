-- ============================================
-- Diagnostic du problème partenaireId
-- ============================================

-- 1. Vérifier les activités et leurs partenaire_id
SELECT 
    id,
    nom,
    partenaire_id,
    CASE 
        WHEN partenaire_id IS NULL THEN '❌ NULL'
        WHEN partenaire_id = 0 THEN '❌ ZERO'
        ELSE '✅ OK'
    END as statut
FROM activite;

-- 2. Vérifier les partenaires existants
SELECT id, nom_entreprise, user_id FROM partenaire;

-- 3. Vérifier les utilisateurs
SELECT id, name, prenom, email FROM users;

-- 4. Trouver les activités sans partenaire_id valide
SELECT 
    a.id,
    a.nom,
    a.partenaire_id,
    p.nom_entreprise
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id
WHERE a.partenaire_id IS NULL OR a.partenaire_id = 0 OR p.id IS NULL;

-- ============================================
-- SOLUTION: Corriger les partenaire_id
-- ============================================

-- Option 1: Si vous avez UN SEUL partenaire (ID = 1)
-- Mettre à jour toutes les activités pour utiliser ce partenaire
UPDATE activite 
SET partenaire_id = 1 
WHERE partenaire_id IS NULL OR partenaire_id = 0;

-- Option 2: Si vous avez plusieurs partenaires
-- Vous devez associer manuellement chaque activité à son partenaire
-- Exemple:
-- UPDATE activite SET partenaire_id = 1 WHERE id = 1;
-- UPDATE activite SET partenaire_id = 2 WHERE id = 2;

-- ============================================
-- Vérification après correction
-- ============================================

-- Vérifier que toutes les activités ont un partenaire_id valide
SELECT 
    COUNT(*) as total_activites,
    SUM(CASE WHEN partenaire_id IS NULL OR partenaire_id = 0 THEN 1 ELSE 0 END) as sans_partenaire,
    SUM(CASE WHEN partenaire_id > 0 THEN 1 ELSE 0 END) as avec_partenaire
FROM activite;

-- Afficher les activités avec leurs partenaires
SELECT 
    a.id as activite_id,
    a.nom as activite_nom,
    a.partenaire_id,
    p.nom_entreprise as partenaire_nom,
    u.email as partenaire_email
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id
LEFT JOIN users u ON p.user_id = u.id;

-- ============================================
-- Test de notification
-- ============================================

-- Vérifier les notifications existantes
SELECT 
    n.id,
    n.user_id,
    n.user_type,
    n.type,
    n.titre,
    n.lue,
    n.date_creation,
    u.email as destinataire_email
FROM notification n
LEFT JOIN users u ON n.user_id = u.id
ORDER BY n.date_creation DESC;

-- Compter les notifications par type d'utilisateur
SELECT 
    user_type,
    COUNT(*) as nombre,
    SUM(CASE WHEN lue = 0 THEN 1 ELSE 0 END) as non_lues
FROM notification
GROUP BY user_type;
