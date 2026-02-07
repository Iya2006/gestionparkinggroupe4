-- ============================================
-- MIGRATION: Ajouter colonne photo_path à la table utilisateurs
-- Date: 2026-01-24
-- ============================================

USE parking_management;

-- Ajouter la colonne photo_path si elle n'existe pas
ALTER TABLE utilisateurs ADD COLUMN photo_path VARCHAR(500) NULL DEFAULT NULL;

-- Vérification
SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_NAME = 'utilisateurs' AND COLUMN_NAME = 'photo_path';
