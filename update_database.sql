-- Script pour ajouter le champ partenaire_id à la table produits
-- Exécutez ce script dans votre base de données MySQL

-- 1. Ajouter la colonne partenaire_id si elle n'existe pas
ALTER TABLE produits 
ADD COLUMN IF NOT EXISTS partenaire_id INT DEFAULT NULL;

-- 2. Mettre à jour les produits existants avec un partenaire par défaut (optionnel)
-- Remplacez 1 par l'ID d'un partenaire existant dans votre table user
-- UPDATE produits SET partenaire_id = 1 WHERE partenaire_id IS NULL;

-- 3. Vérifier la structure de la table
DESCRIBE produits;

-- Note: Pour que les statistiques fonctionnent correctement, 
-- assurez-vous que chaque produit a un partenaire_id valide
