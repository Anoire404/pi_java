-- ============================================
-- Script de Création de la Table Notification
-- ============================================

-- Supprimer la table si elle existe déjà
DROP TABLE IF EXISTS notification;

-- Créer la table notification
CREATE TABLE notification (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    user_type VARCHAR(20) NOT NULL COMMENT 'CLIENT ou PARTENAIRE',
    type VARCHAR(50) NOT NULL COMMENT 'NOUVELLE_DEMANDE, ACCEPTATION, REFUS, PAIEMENT, etc.',
    titre VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    lue BOOLEAN DEFAULT FALSE,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    activite_id INT DEFAULT NULL,
    demande_id INT DEFAULT NULL,
    
    INDEX idx_user (user_id, user_type),
    INDEX idx_lue (lue),
    INDEX idx_date (date_creation),
    
    FOREIGN KEY (activite_id) REFERENCES activite(id) ON DELETE CASCADE,
    FOREIGN KEY (demande_id) REFERENCES participation_demande(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Commentaires sur la table
ALTER TABLE notification COMMENT = 'Table des notifications pour clients et partenaires';

-- ============================================
-- Exemples de Notifications
-- ============================================

-- Notification pour un partenaire (nouvelle demande)
INSERT INTO notification (user_id, user_type, type, titre, message, activite_id, demande_id) 
VALUES (
    1, 
    'PARTENAIRE', 
    'NOUVELLE_DEMANDE', 
    '🔔 Nouvelle demande de participation',
    'Sara Bennejma souhaite participer à votre activité "Go Trip - Zaghouan"',
    1,
    1
);

-- Notification pour un client (acceptation)
INSERT INTO notification (user_id, user_type, type, titre, message, activite_id, demande_id) 
VALUES (
    1, 
    'CLIENT', 
    'ACCEPTATION', 
    '✅ Demande acceptée !',
    'Votre demande pour "Go Trip - Zaghouan" a été acceptée. Vous pouvez maintenant procéder au paiement.',
    1,
    1
);

-- Notification pour un client (refus)
INSERT INTO notification (user_id, user_type, type, titre, message, activite_id, demande_id) 
VALUES (
    2, 
    'CLIENT', 
    'REFUS', 
    '❌ Demande refusée',
    'Votre demande pour "Amine - Zaghouan" a été refusée. Consultez d\'autres activités disponibles.',
    2,
    2
);

-- ============================================
-- Requêtes Utiles
-- ============================================

-- Compter les notifications non lues d'un utilisateur
-- SELECT COUNT(*) FROM notification WHERE user_id=1 AND user_type='CLIENT' AND lue=false;

-- Récupérer toutes les notifications d'un client
-- SELECT * FROM notification WHERE user_id=1 AND user_type='CLIENT' ORDER BY date_creation DESC;

-- Marquer une notification comme lue
-- UPDATE notification SET lue=true WHERE id=1;

-- Marquer toutes les notifications d'un utilisateur comme lues
-- UPDATE notification SET lue=true WHERE user_id=1 AND user_type='CLIENT';

-- Supprimer les notifications de plus de 30 jours
-- DELETE FROM notification WHERE date_creation < DATE_SUB(NOW(), INTERVAL 30 DAY);

-- Supprimer toutes les notifications d'un utilisateur
-- DELETE FROM notification WHERE user_id=1 AND user_type='CLIENT';

-- ============================================
-- Vérification
-- ============================================

-- Afficher la structure de la table
DESCRIBE notification;

-- Afficher toutes les notifications
SELECT * FROM notification ORDER BY date_creation DESC;

-- Statistiques par type
SELECT type, COUNT(*) as nombre FROM notification GROUP BY type;

-- Statistiques par utilisateur
SELECT user_type, COUNT(*) as nombre FROM notification GROUP BY user_type;
