-- ========================================
-- DIAGNOSTIC COMPLET DES NOTIFICATIONS
-- ========================================

-- 1. Vérifier la structure de la table partenaire
SELECT '=== TABLE PARTENAIRE ===' as info;
SELECT id, nom_entreprise, user_id, email FROM partenaire;

-- 2. Vérifier la structure de la table users
SELECT '=== TABLE USERS (PARTENAIRES) ===' as info;
SELECT u.id, u.name, u.prenom, u.email, u.role 
FROM users u
WHERE u.id IN (SELECT user_id FROM partenaire);

-- 3. Vérifier les activités et leurs partenaires
SELECT '=== ACTIVITES ET PARTENAIRES ===' as info;
SELECT 
    a.id as activite_id,
    a.nom as activite_nom,
    a.partenaire_id,
    p.id as partenaire_table_id,
    p.user_id as partenaire_user_id,
    p.nom_entreprise,
    u.email as partenaire_email
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id
LEFT JOIN users u ON p.user_id = u.id;

-- 4. Vérifier les notifications existantes
SELECT '=== NOTIFICATIONS EXISTANTES ===' as info;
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

-- 5. Vérifier les demandes de participation
SELECT '=== DEMANDES DE PARTICIPATION ===' as info;
SELECT 
    pd.id,
    pd.activite_id,
    pd.client_id,
    pd.client_nom,
    pd.statut,
    a.nom as activite_nom,
    a.partenaire_id
FROM participation_demande pd
LEFT JOIN activite a ON pd.activite_id = a.id
ORDER BY pd.id DESC;

-- 6. Vérifier la correspondance complète
SELECT '=== CORRESPONDANCE COMPLETE ===' as info;
SELECT 
    'Activité' as type,
    a.id,
    a.nom,
    a.partenaire_id as ref_id,
    p.user_id as user_id_final,
    u.email
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id
LEFT JOIN users u ON p.user_id = u.id;
