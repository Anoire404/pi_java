-- NEXORA - Configuration de la base de données
-- Base de données: java
-- Host: localhost:3306

-- Table des notifications
CREATE TABLE IF NOT EXISTS notification (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    user_type VARCHAR(20) NOT NULL COMMENT 'CLIENT ou PARTENAIRE',
    type VARCHAR(50) NOT NULL COMMENT 'NOUVELLE_DEMANDE, ACCEPTATION, REFUS, PAIEMENT, ANNULATION',
    titre VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    lue BOOLEAN DEFAULT FALSE,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    activite_id INT,
    demande_id INT,
    INDEX idx_user (user_id, user_type),
    INDEX idx_lue (lue),
    INDEX idx_date (date_creation)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Ajouter la colonne description à la table activite si elle n'existe pas
ALTER TABLE activite 
ADD COLUMN IF NOT EXISTS description TEXT NULL 
COMMENT 'Description détaillée de l\'activité';

-- Vérifier la structure des tables principales
SHOW TABLES;

-- Afficher la structure de la table activite
DESCRIBE activite;

-- Afficher la structure de la table notification
DESCRIBE notification;

-- Afficher la structure de la table participation_demande
DESCRIBE participation_demande;

-- Afficher la structure de la table paiement
DESCRIBE paiement;

-- Afficher la structure de la table partenaire
DESCRIBE partenaire;
