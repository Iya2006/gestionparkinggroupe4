-- Script de correction pour la table journal_activites
-- Ce script vérifie et corrige la structure de la table

USE parking_management;

-- Vérifier la structure actuelle
DESCRIBE journal_activites;

-- Option 1: Si la colonne s'appelle 'id_log', la renommer en 'id_journal'
-- Décommentez cette ligne si nécessaire:
-- ALTER TABLE journal_activites CHANGE COLUMN id_log id_journal BIGINT AUTO_INCREMENT;

-- Option 2: Si la table n'existe pas ou a une mauvaise structure, la recréer
-- Décommentez ce bloc si nécessaire:
/*
DROP TABLE IF EXISTS journal_activites;

CREATE TABLE journal_activites (
    id_journal BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_utilisateur INT,
    action VARCHAR(100) NOT NULL,
    module VARCHAR(50) NOT NULL,
    description TEXT,
    ip_address VARCHAR(45),
    date_action TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_utilisateur) REFERENCES utilisateurs(id_utilisateur) ON DELETE SET NULL,
    INDEX idx_utilisateur (id_utilisateur),
    INDEX idx_date (date_action),
    INDEX idx_module (module)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
*/

-- Afficher la structure finale
DESCRIBE journal_activites;

-- Afficher quelques logs pour vérification
SELECT COUNT(*) as total_logs FROM journal_activites;
SELECT * FROM journal_activites ORDER BY date_action DESC LIMIT 5;
