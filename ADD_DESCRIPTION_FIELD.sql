-- ========================================
-- AJOUTER LE CHAMP DESCRIPTION À LA TABLE ACTIVITE
-- ========================================

-- Ajouter la colonne description
ALTER TABLE activite 
ADD COLUMN description TEXT NULL AFTER nom;

-- Vérifier la structure
DESCRIBE activite;

-- Exemple de mise à jour pour les activités existantes
UPDATE activite 
SET description = CONCAT('Découvrez notre activité ', nom, ' à ', lieu, '. Une expérience unique vous attend!')
WHERE description IS NULL;

SELECT id, nom, description FROM activite;
