-- Script pour vérifier et corriger la structure de la table journal_activites
USE parking_management;

-- Afficher la structure actuelle de la table
DESCRIBE journal_activites;

-- Afficher quelques enregistrements pour voir les données
SELECT * FROM journal_activites LIMIT 10;
