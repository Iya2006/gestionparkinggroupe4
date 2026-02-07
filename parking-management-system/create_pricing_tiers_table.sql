-- ============================================
-- NOUVELLE TABLE PRICING_TIERS (Système Professionnel)
-- ============================================

-- Supprimer l'ancienne table si elle existe
DROP TABLE IF EXISTS pricing_tiers;

-- Créer la nouvelle table avec support des paliers tarifaires
CREATE TABLE pricing_tiers (
    id_tier INT AUTO_INCREMENT PRIMARY KEY,
    id_vehicle_type INT NOT NULL,
    tier_name VARCHAR(100) NOT NULL,
    
    -- Plage de durée (en minutes)
    duration_from_minutes INT NOT NULL,
    duration_to_minutes INT NULL,  -- NULL = illimité
    
    -- Tarification
    rate_amount DECIMAL(10,2) NOT NULL,
    rate_type ENUM('FLAT', 'HOURLY') NOT NULL DEFAULT 'HOURLY',
    
    -- Plafond journalier
    daily_maximum DECIMAL(10,2) NULL,
    
    -- Période de grâce (minutes gratuites)
    grace_period_minutes INT NULL DEFAULT 15,
    
    -- Métadonnées
    priority INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Clés étrangères
    FOREIGN KEY (id_vehicle_type) REFERENCES types_vehicules(id_type) ON DELETE CASCADE,
    
    -- Index pour performance
    INDEX idx_vehicle_type (id_vehicle_type),
    INDEX idx_active (active),
    INDEX idx_duration (duration_from_minutes, duration_to_minutes)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- DONNÉES INITIALES - CONFIGURATION PROFESSIONNELLE
-- ============================================

-- VOITURE (ID 1) - Tarification par paliers
INSERT INTO pricing_tiers (id_vehicle_type, tier_name, duration_from_minutes, duration_to_minutes, rate_amount, rate_type, daily_maximum, grace_period_minutes, priority) VALUES
(1, 'Voiture - Première heure', 0, 60, 5000.00, 'FLAT', 25000.00, 15, 1),
(1, 'Voiture - 2-3 heures', 61, 180, 3000.00, 'HOURLY', 25000.00, 15, 2),
(1, 'Voiture - Au-delà de 3h', 181, NULL, 2000.00, 'HOURLY', 25000.00, 15, 3);

-- MOTO (ID 2) - Tarification simplifiée
INSERT INTO pricing_tiers (id_vehicle_type, tier_name, duration_from_minutes, duration_to_minutes, rate_amount, rate_type, daily_maximum, grace_period_minutes, priority) VALUES
(2, 'Moto - Première heure', 0, 60, 2000.00, 'FLAT', 10000.00, 15, 1),
(2, 'Moto - Au-delà d\'1h', 61, NULL, 1500.00, 'HOURLY', 10000.00, 15, 2);

-- CAMION (ID 3) - Tarif premium
INSERT INTO pricing_tiers (id_vehicle_type, tier_name, duration_from_minutes, duration_to_minutes, rate_amount, rate_type, daily_maximum, grace_period_minutes, priority) VALUES
(3, 'Camion - Toute durée', 0, NULL, 30000.00, 'HOURLY', 150000.00, 15, 1);

-- VAN (ID 4) - Tarif intermédiaire
INSERT INTO pricing_tiers (id_vehicle_type, tier_name, duration_from_minutes, duration_to_minutes, rate_amount, rate_type, daily_maximum, grace_period_minutes, priority) VALUES
(4, 'Van - Première heure', 0, 60, 7000.00, 'FLAT', 35000.00, 15, 1),
(4, 'Van - Au-delà d\'1h', 61, NULL, 5000.00, 'HOURLY', 35000.00, 15, 2);

-- BUS (ID 5) - Tarif premium comme camion
INSERT INTO pricing_tiers (id_vehicle_type, tier_name, duration_from_minutes, duration_to_minutes, rate_amount, rate_type, daily_maximum, grace_period_minutes, priority) VALUES
(5, 'Bus - Toute durée', 0, NULL, 30000.00, 'HOURLY', 150000.00, 15, 1);

-- ============================================
-- VÉRIFICATION
-- ============================================
SELECT 
    pt.tier_name,
    tv.nom_type AS vehicle_type,
    CONCAT(pt.duration_from_minutes, '-', IFNULL(pt.duration_to_minutes, '∞'), ' min') AS duration_range,
    CONCAT(pt.rate_amount, ' GNF (', pt.rate_type, ')') AS rate,
    CONCAT('Max: ', IFNULL(pt.daily_maximum, 'Aucun'), ' GNF') AS daily_max,
    CONCAT('Grâce: ', pt.grace_period_minutes, ' min') AS grace_period
FROM pricing_tiers pt
JOIN types_vehicules tv ON pt.id_vehicle_type = tv.id_type
WHERE pt.active = 1
ORDER BY tv.nom_type, pt.priority;
