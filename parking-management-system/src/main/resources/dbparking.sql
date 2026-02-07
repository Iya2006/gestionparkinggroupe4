-- ============================================
-- PARKING MANAGEMENT SYSTEM - DATABASE SCHEMA
-- Version: 1.0
-- MySQL 8.0+
-- ============================================

-- Suppression de la base si elle existe
DROP DATABASE IF EXISTS parking_management;

-- Création de la base de données
CREATE DATABASE parking_management 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE parking_management;

-- ============================================
-- TABLE: roles
-- Description: Définit les rôles utilisateurs
-- ============================================
CREATE TABLE roles (
    id_role INT AUTO_INCREMENT PRIMARY KEY,
    nom_role VARCHAR(50) NOT NULL UNIQUE,
    description TEXT,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_nom_role CHECK (nom_role IN ('ADMINISTRATEUR', 'CAISSIER', 'GESTIONNAIRE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TABLE: utilisateurs
-- Description: Gère les comptes utilisateurs
-- ============================================
CREATE TABLE utilisateurs (
    id_utilisateur INT AUTO_INCREMENT PRIMARY KEY,
    identifiant VARCHAR(50) NOT NULL UNIQUE,
    mot_de_passe VARCHAR(255) NOT NULL,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE,
    telephone VARCHAR(20),
    id_role INT NOT NULL,
    statut ENUM('ACTIF', 'INACTIF', 'SUSPENDU') DEFAULT 'ACTIF',
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    derniere_connexion TIMESTAMP NULL,
    created_by INT,
    FOREIGN KEY (id_role) REFERENCES roles(id_role) ON DELETE RESTRICT,
    FOREIGN KEY (created_by) REFERENCES utilisateurs(id_utilisateur) ON DELETE SET NULL,
    INDEX idx_identifiant (identifiant),
    INDEX idx_statut (statut),
    INDEX idx_role (id_role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TABLE: zones_parking
-- Description: Zones du parking (A, B, C, etc.)
-- ============================================
CREATE TABLE zones_parking (
    id_zone INT AUTO_INCREMENT PRIMARY KEY,
    nom_zone VARCHAR(50) NOT NULL UNIQUE,
    description TEXT,
    capacite_totale INT NOT NULL,
    statut ENUM('ACTIVE', 'INACTIVE', 'MAINTENANCE') DEFAULT 'ACTIVE',
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_capacite CHECK (capacite_totale > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TABLE: places_parking
-- Description: Places individuelles de parking
-- ============================================
CREATE TABLE places_parking (
    id_place INT AUTO_INCREMENT PRIMARY KEY,
    numero_place VARCHAR(20) NOT NULL UNIQUE,
    id_zone INT NOT NULL,
    type_place ENUM('STANDARD', 'HANDICAPE', 'MOTO', 'VIP') DEFAULT 'STANDARD',
    statut ENUM('LIBRE', 'OCCUPEE', 'RESERVEE', 'HORS_SERVICE') DEFAULT 'LIBRE',
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_zone) REFERENCES zones_parking(id_zone) ON DELETE CASCADE,
    INDEX idx_statut (statut),
    INDEX idx_zone (id_zone),
    INDEX idx_numero (numero_place)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TABLE: types_vehicules
-- Description: Catégories de véhicules
-- ============================================
CREATE TABLE types_vehicules (
    id_type INT AUTO_INCREMENT PRIMARY KEY,
    nom_type VARCHAR(50) NOT NULL UNIQUE,
    description TEXT,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_nom_type CHECK (nom_type IN ('VOITURE', 'MOTO', 'CAMION', 'VAN', 'BUS'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TABLE: vehicules
-- Description: Enregistrement des véhicules
-- ============================================
CREATE TABLE vehicules (
    id_vehicule INT AUTO_INCREMENT PRIMARY KEY,
    immatriculation VARCHAR(20) NOT NULL UNIQUE,
    id_type INT NOT NULL,
    marque VARCHAR(100),
    modele VARCHAR(100),
    couleur VARCHAR(50),
    proprietaire_nom VARCHAR(200),
    proprietaire_telephone VARCHAR(20),
    date_enregistrement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_type) REFERENCES types_vehicules(id_type) ON DELETE RESTRICT,
    INDEX idx_immatriculation (immatriculation),
    INDEX idx_type (id_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TABLE: tarifs
-- Description: Grille tarifaire
-- ============================================
CREATE TABLE tarifs (
    id_tarif INT AUTO_INCREMENT PRIMARY KEY,
    nom_tarif VARCHAR(100) NOT NULL,
    id_type_vehicule INT NOT NULL,
    type_tarif ENUM('HORAIRE', 'FORFAIT_JOUR', 'FORFAIT_SEMAINE', 'FORFAIT_MOIS') NOT NULL,
    montant DECIMAL(10, 2) NOT NULL,
    duree_minutes INT, -- NULL pour tarif horaire
    date_debut DATE NOT NULL,
    date_fin DATE,
    actif BOOLEAN DEFAULT TRUE,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_type_vehicule) REFERENCES types_vehicules(id_type) ON DELETE CASCADE,
    CONSTRAINT chk_montant CHECK (montant >= 0),
    INDEX idx_actif (actif),
    INDEX idx_dates (date_debut, date_fin)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TABLE: stationnements
-- Description: Sessions de stationnement
-- ============================================
CREATE TABLE stationnements (
    id_stationnement INT AUTO_INCREMENT PRIMARY KEY,
    id_vehicule INT NOT NULL,
    id_place INT NOT NULL,
    heure_entree TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    heure_sortie TIMESTAMP NULL,
    duree_minutes INT,
    id_agent_entree INT NOT NULL,
    id_agent_sortie INT,
    statut ENUM('EN_COURS', 'TERMINE', 'ANNULE') DEFAULT 'EN_COURS',
    observations TEXT,
    FOREIGN KEY (id_vehicule) REFERENCES vehicules(id_vehicule) ON DELETE CASCADE,
    FOREIGN KEY (id_place) REFERENCES places_parking(id_place) ON DELETE RESTRICT,
    FOREIGN KEY (id_agent_entree) REFERENCES utilisateurs(id_utilisateur) ON DELETE RESTRICT,
    FOREIGN KEY (id_agent_sortie) REFERENCES utilisateurs(id_utilisateur) ON DELETE RESTRICT,
    INDEX idx_vehicule (id_vehicule),
    INDEX idx_place (id_place),
    INDEX idx_statut (statut),
    INDEX idx_heure_entree (heure_entree),
    INDEX idx_heure_sortie (heure_sortie)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TABLE: paiements
-- Description: Transactions de paiement
-- ============================================
CREATE TABLE paiements (
    id_paiement INT AUTO_INCREMENT PRIMARY KEY,
    id_stationnement INT NOT NULL UNIQUE,
    montant_du DECIMAL(10, 2) NOT NULL,
    montant_paye DECIMAL(10, 2) NOT NULL,
    montant_rendu DECIMAL(10, 2) DEFAULT 0,
    mode_paiement ENUM('ESPECES', 'CARTE_BANCAIRE', 'MOBILE_MONEY', 'CHEQUE') NOT NULL,
    id_tarif_applique INT,
    reference_transaction VARCHAR(100) UNIQUE,
    date_paiement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    id_caissier INT NOT NULL,
    statut ENUM('COMPLETE', 'PARTIEL', 'REMBOURSE', 'ANNULE') DEFAULT 'COMPLETE',
    FOREIGN KEY (id_stationnement) REFERENCES stationnements(id_stationnement) ON DELETE CASCADE,
    FOREIGN KEY (id_tarif_applique) REFERENCES tarifs(id_tarif) ON DELETE SET NULL,
    FOREIGN KEY (id_caissier) REFERENCES utilisateurs(id_utilisateur) ON DELETE RESTRICT,
    CONSTRAINT chk_montants CHECK (montant_du >= 0 AND montant_paye >= 0 AND montant_rendu >= 0),
    INDEX idx_stationnement (id_stationnement),
    INDEX idx_date_paiement (date_paiement),
    INDEX idx_caissier (id_caissier),
    INDEX idx_mode (mode_paiement)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TABLE: journal_activites
-- Description: Journalisation des actions
-- ============================================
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

-- ============================================
-- TABLE: configuration_systeme
-- Description: Paramètres système
-- ============================================
CREATE TABLE configuration_systeme (
    id_config INT AUTO_INCREMENT PRIMARY KEY,
    cle_config VARCHAR(100) NOT NULL UNIQUE,
    valeur_config TEXT NOT NULL,
    description TEXT,
    type_valeur ENUM('STRING', 'INTEGER', 'DECIMAL', 'BOOLEAN', 'JSON') DEFAULT 'STRING',
    date_modification TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    modifie_par INT,
    FOREIGN KEY (modifie_par) REFERENCES utilisateurs(id_utilisateur) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TRIGGERS
-- ============================================

-- Trigger: Mise à jour automatique du statut de la place
DELIMITER //
CREATE TRIGGER trg_place_occupee_after_stationnement_insert
AFTER INSERT ON stationnements
FOR EACH ROW
BEGIN
    IF NEW.statut = 'EN_COURS' THEN
        UPDATE places_parking 
        SET statut = 'OCCUPEE' 
        WHERE id_place = NEW.id_place;
    END IF;
END//

CREATE TRIGGER trg_place_libre_after_stationnement_update
AFTER UPDATE ON stationnements
FOR EACH ROW
BEGIN
    IF NEW.statut = 'TERMINE' AND OLD.statut = 'EN_COURS' THEN
        UPDATE places_parking 
        SET statut = 'LIBRE' 
        WHERE id_place = NEW.id_place;
    END IF;
END//

-- Trigger: Calcul automatique de la durée de stationnement
CREATE TRIGGER trg_calcul_duree_stationnement
BEFORE UPDATE ON stationnements
FOR EACH ROW
BEGIN
    IF NEW.heure_sortie IS NOT NULL AND OLD.heure_sortie IS NULL THEN
        SET NEW.duree_minutes = TIMESTAMPDIFF(MINUTE, NEW.heure_entree, NEW.heure_sortie);
    END IF;
END//

DELIMITER ;

-- ============================================
-- VUES
-- ============================================

-- Vue: Dashboard statistiques en temps réel
CREATE VIEW v_dashboard_stats AS
SELECT 
    (SELECT COUNT(*) FROM places_parking WHERE statut = 'LIBRE') AS places_libres,
    (SELECT COUNT(*) FROM places_parking WHERE statut = 'OCCUPEE') AS places_occupees,
    (SELECT COUNT(*) FROM stationnements WHERE statut = 'EN_COURS') AS vehicules_actuels,
    (SELECT COALESCE(SUM(montant_paye), 0) FROM paiements WHERE DATE(date_paiement) = CURDATE()) AS recettes_jour,
    (SELECT COUNT(*) FROM stationnements WHERE DATE(heure_entree) = CURDATE()) AS entrees_jour;

-- Vue: Places disponibles par zone
CREATE VIEW v_places_disponibles AS
SELECT 
    z.id_zone,
    z.nom_zone,
    z.capacite_totale,
    COUNT(CASE WHEN p.statut = 'LIBRE' THEN 1 END) AS places_libres,
    COUNT(CASE WHEN p.statut = 'OCCUPEE' THEN 1 END) AS places_occupees,
    ROUND((COUNT(CASE WHEN p.statut = 'OCCUPEE' THEN 1 END) / z.capacite_totale) * 100, 2) AS taux_occupation
FROM zones_parking z
LEFT JOIN places_parking p ON z.id_zone = p.id_zone
WHERE z.statut = 'ACTIVE'
GROUP BY z.id_zone, z.nom_zone, z.capacite_totale;

-- Vue: Historique complet des stationnements
CREATE VIEW v_historique_stationnements AS
SELECT 
    s.id_stationnement,
    v.immatriculation,
    tv.nom_type AS type_vehicule,
    pl.numero_place,
    z.nom_zone,
    s.heure_entree,
    s.heure_sortie,
    s.duree_minutes,
    COALESCE(p.montant_paye, 0) AS montant_paye,
    p.mode_paiement,
    u1.nom AS agent_entree,
    u2.nom AS agent_sortie,
    s.statut
FROM stationnements s
INNER JOIN vehicules v ON s.id_vehicule = v.id_vehicule
INNER JOIN types_vehicules tv ON v.id_type = tv.id_type
INNER JOIN places_parking pl ON s.id_place = pl.id_place
INNER JOIN zones_parking z ON pl.id_zone = z.id_zone
INNER JOIN utilisateurs u1 ON s.id_agent_entree = u1.id_utilisateur
LEFT JOIN utilisateurs u2 ON s.id_agent_sortie = u2.id_utilisateur
LEFT JOIN paiements p ON s.id_stationnement = p.id_stationnement
ORDER BY s.heure_entree DESC;

-- ============================================
-- DONNÉES INITIALES
-- ============================================

-- Insertion des rôles
INSERT INTO roles (nom_role, description) VALUES
('ADMINISTRATEUR', 'Accès complet au système'),
('CAISSIER', 'Gestion des entrées, sorties et paiements'),
('GESTIONNAIRE', 'Consultation des rapports et statistiques');

-- Insertion de l'administrateur par défaut (mot de passe: Admin@123)
-- Hash SHA-256 de "Admin@123" pour l'exemple
INSERT INTO utilisateurs (identifiant, mot_de_passe, nom, prenom, email, id_role, statut) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Administrateur', 'Système', 'admin@parking.com', 1, 'ACTIF');

-- Insertion des types de véhicules
INSERT INTO types_vehicules (nom_type, description) VALUES
('VOITURE', 'Véhicule léger de tourisme'),
('MOTO', 'Deux-roues motorisé'),
('CAMION', 'Véhicule utilitaire lourd'),
('VAN', 'Véhicule utilitaire léger'),
('BUS', 'Transport en commun');

-- Insertion des zones de parking
INSERT INTO zones_parking (nom_zone, description, capacite_totale) VALUES
('Zone A', 'Zone principale - Entrée Est', 50),
('Zone B', 'Zone secondaire - Entrée Ouest', 30),
('Zone C', 'Zone VIP et handicapés', 20);

-- Insertion des places de parking
-- Zone A (50 places)
INSERT INTO places_parking (numero_place, id_zone, type_place) 
SELECT CONCAT('A', LPAD(seq, 3, '0')), 1, 'STANDARD'
FROM (
    SELECT (@row := @row + 1) AS seq
    FROM information_schema.tables t1, information_schema.tables t2, (SELECT @row := 0) r
    LIMIT 45
) AS numbers;

INSERT INTO places_parking (numero_place, id_zone, type_place) VALUES
('A046', 1, 'HANDICAPE'),
('A047', 1, 'HANDICAPE'),
('A048', 1, 'VIP'),
('A049', 1, 'VIP'),
('A050', 1, 'VIP');

-- Zone B (30 places)
INSERT INTO places_parking (numero_place, id_zone, type_place) 
SELECT CONCAT('B', LPAD(seq, 3, '0')), 2, 'STANDARD'
FROM (
    SELECT (@row2 := @row2 + 1) AS seq
    FROM information_schema.tables t1, information_schema.tables t2, (SELECT @row2 := 0) r
    LIMIT 28
) AS numbers;

INSERT INTO places_parking (numero_place, id_zone, type_place) VALUES
('B029', 2, 'HANDICAPE'),
('B030', 2, 'HANDICAPE');

-- Zone C (20 places motos)
INSERT INTO places_parking (numero_place, id_zone, type_place) 
SELECT CONCAT('C', LPAD(seq, 3, '0')), 3, 'MOTO'
FROM (
    SELECT (@row3 := @row3 + 1) AS seq
    FROM information_schema.tables t1, information_schema.tables t2, (SELECT @row3 := 0) r
    LIMIT 20
) AS numbers;

-- Insertion des tarifs
INSERT INTO tarifs (nom_tarif, id_type_vehicule, type_tarif, montant, duree_minutes, date_debut) VALUES
('Voiture - Tarif horaire', 1, 'HORAIRE', 500.00, 60, CURDATE()),
('Voiture - Forfait journée', 1, 'FORFAIT_JOUR', 3000.00, 1440, CURDATE()),
('Moto - Tarif horaire', 2, 'HORAIRE', 200.00, 60, CURDATE()),
('Moto - Forfait journée', 2, 'FORFAIT_JOUR', 1000.00, 1440, CURDATE()),
('Camion - Tarif horaire', 3, 'HORAIRE', 1000.00, 60, CURDATE());

-- Configuration système
INSERT INTO configuration_systeme (cle_config, valeur_config, description, type_valeur) VALUES
('NOM_PARKING', 'Parking Management System', 'Nom de l\'établissement', 'STRING'),
('DEVISE', 'GNF', 'Devise utilisée', 'STRING'),
('DUREE_GRACE_MINUTES', '15', 'Durée de grâce en minutes', 'INTEGER'),
('EMAIL_CONTACT', 'contact@parking.com', 'Email de contact', 'STRING'),
('TELEPHONE_CONTACT', '+224 XXX XXX XXX', 'Téléphone de contact', 'STRING');

-- ============================================
-- PROCÉDURES STOCKÉES
-- ============================================

DELIMITER //

-- Procédure: Obtenir les statistiques mensuelles
CREATE PROCEDURE sp_statistiques_mensuelles(IN p_mois INT, IN p_annee INT)
BEGIN
    SELECT 
        DATE(heure_entree) AS date,
        COUNT(DISTINCT id_stationnement) AS nombre_vehicules,
        COALESCE(SUM(p.montant_paye), 0) AS recettes
    FROM stationnements s
    LEFT JOIN paiements p ON s.id_stationnement = p.id_stationnement
    WHERE MONTH(s.heure_entree) = p_mois 
    AND YEAR(s.heure_entree) = p_annee
    GROUP BY DATE(heure_entree)
    ORDER BY date;
END//

-- Procédure: Nettoyer les anciennes entrées du journal
CREATE PROCEDURE sp_nettoyer_journal(IN p_jours INT)
BEGIN
    DELETE FROM journal_activites 
    WHERE date_action < DATE_SUB(CURDATE(), INTERVAL p_jours DAY);
END//

DELIMITER ;

-- ============================================
-- INDEX SUPPLÉMENTAIRES POUR PERFORMANCE
-- ============================================

-- Index composites pour les requêtes fréquentes
CREATE INDEX idx_stationnement_date_statut ON stationnements(heure_entree, statut);
CREATE INDEX idx_paiement_date_mode ON paiements(date_paiement, mode_paiement);

-- ============================================
-- FIN DU SCRIPT
-- ============================================

-- Affichage du résumé
SELECT 'Base de données créée avec succès!' AS message;
SELECT COUNT(*) AS total_places FROM places_parking;
SELECT nom_zone, COUNT(*) AS nombre_places FROM places_parking p
INNER JOIN zones_parking z ON p.id_zone = z.id_zone
GROUP BY nom_zone;

select *from utilisateurs;

select *from journal_activites;
select *from vehicules;
select *from tarifs;


