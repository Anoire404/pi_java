-- Vérifier la structure complète pour les notifications partenaire

-- 1. Vérifier la table partenaire
SELECT 'TABLE PARTENAIRE' as info;
SELECT id, nom_entreprise, user_id, email FROM partenaire;

-- 2. Vérifier les users qui sont partenaires
SELECT 'USERS PARTENAIRES' as info;
SELECT u.id, u.name, u.prenom, u.email, u.role 
FROM users u
WHERE u.id IN (SELECT user_id FROM partenaire);

-- 3. Vérifier les activités
SELECT 'ACTIVITES' as info;
SELECT id, nom, partenaire_id FROM activite;

-- 4. Vérifier la correspondance complète
SELECT 'CORRESPONDANCE COMPLETE' as info;
SELECT 
    a.id as activite_id,
    a.nom as activite_nom,
    a.partenaire_id,
    p.user_id as partenaire_user_id,
    u.email as partenaire_email
FROM activite a
LEFT JOIN partenaire p ON a.partenaire_id = p.id
LEFT JOIN users u ON p.user_id = u.id;

-- 5. Vérifier les notifications existantes
SELECT 'NOTIFICATIONS' as info;
SELECT 
    n.id,
    n.user_id,
    n.user_type,
    n.type,
    n.titre,
    n.lue,
    u.email as destinataire
FROM notification n
LEFT JOIN users u ON n.user_id = u.id
ORDER BY n.date_creation DESC
LIMIT 10;
