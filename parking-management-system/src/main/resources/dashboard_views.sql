-- ============================================
-- VUES SQL PREMIUM POUR DASHBOARD ANALYTICS
-- ============================================

USE parking_management;

-- ============================================
-- VUE: v_dashboard_analytics
-- Description: Statistiques complètes pour le dashboard
-- ============================================
CREATE OR REPLACE VIEW v_dashboard_analytics AS
SELECT 
    -- Statistiques temps réel
    (SELECT COUNT(*) FROM places_parking WHERE statut = 'LIBRE') AS places_libres,
    (SELECT COUNT(*) FROM places_parking WHERE statut = 'OCCUPEE') AS places_occupees,
    (SELECT COUNT(*) FROM stationnements WHERE statut = 'EN_COURS') AS vehicules_actuels,
    
    -- Statistiques du jour
    (SELECT COALESCE(SUM(montant_paye), 0) 
     FROM paiements 
     WHERE DATE(date_paiement) = CURDATE()) AS recettes_jour,
    
    (SELECT COUNT(*) 
     FROM stationnements 
     WHERE DATE(heure_entree) = CURDATE()) AS entrees_jour,
    
    (SELECT COUNT(*) 
     FROM stationnements 
     WHERE DATE(heure_sortie) = CURDATE() AND statut = 'TERMINE') AS sorties_jour,
    
    -- Durée moyenne du jour
    (SELECT COALESCE(AVG(duree_minutes), 0) 
     FROM stationnements 
     WHERE DATE(heure_sortie) = CURDATE() AND duree_minutes IS NOT NULL) AS duree_moyenne_jour,
    
    -- Taux d'occupation actuel
    (SELECT ROUND((COUNT(CASE WHEN statut = 'OCCUPEE' THEN 1 END) / COUNT(*)) * 100, 2)
     FROM places_parking) AS taux_occupation,
    
    -- Recettes de la semaine
    (SELECT COALESCE(SUM(montant_paye), 0) 
     FROM paiements 
     WHERE YEARWEEK(date_paiement, 1) = YEARWEEK(CURDATE(), 1)) AS recettes_semaine,
    
    -- Recettes du mois
    (SELECT COALESCE(SUM(montant_paye), 0) 
     FROM paiements 
     WHERE YEAR(date_paiement) = YEAR(CURDATE()) 
     AND MONTH(date_paiement) = MONTH(CURDATE())) AS recettes_mois,
    
    -- Véhicules de la semaine
    (SELECT COUNT(*) 
     FROM stationnements 
     WHERE YEARWEEK(heure_entree, 1) = YEARWEEK(CURDATE(), 1)) AS vehicules_semaine,
    
    -- Ticket moyen du jour
    (SELECT COALESCE(AVG(montant_paye), 0) 
     FROM paiements 
     WHERE DATE(date_paiement) = CURDATE()) AS ticket_moyen_jour;

-- ============================================
-- VUE: v_revenue_trends
-- Description: Évolution des revenus avec comparaisons
-- ============================================
CREATE OR REPLACE VIEW v_revenue_trends AS
SELECT 
    DATE(p.date_paiement) AS date_paiement,
    SUM(p.montant_paye) AS revenus_jour,
    COUNT(DISTINCT p.id_stationnement) AS nombre_paiements,
    AVG(p.montant_paye) AS ticket_moyen,
    
    -- Comparaison avec jour précédent
    LAG(SUM(p.montant_paye)) OVER (ORDER BY DATE(p.date_paiement)) AS revenus_jour_precedent,
    
    -- Variation en pourcentage
    CASE 
        WHEN LAG(SUM(p.montant_paye)) OVER (ORDER BY DATE(p.date_paiement)) > 0 THEN
            ROUND(((SUM(p.montant_paye) - LAG(SUM(p.montant_paye)) OVER (ORDER BY DATE(p.date_paiement))) / 
                   LAG(SUM(p.montant_paye)) OVER (ORDER BY DATE(p.date_paiement))) * 100, 2)
        ELSE 0
    END AS variation_pourcentage,
    
    -- Jour de la semaine
    DAYNAME(p.date_paiement) AS jour_semaine,
    DAYOFWEEK(p.date_paiement) AS numero_jour_semaine
    
FROM paiements p
WHERE p.date_paiement >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)
GROUP BY DATE(p.date_paiement)
ORDER BY DATE(p.date_paiement) DESC;

-- ============================================
-- VUE: v_peak_hours_analysis
-- Description: Analyse des heures de pointe
-- ============================================
CREATE OR REPLACE VIEW v_peak_hours_analysis AS
SELECT 
    HOUR(s.heure_entree) AS heure,
    DAYNAME(s.heure_entree) AS jour_semaine,
    COUNT(*) AS nombre_entrees,
    COALESCE(SUM(p.montant_paye), 0) AS revenus_heure,
    AVG(s.duree_minutes) AS duree_moyenne,
    
    -- Classement par popularité
    RANK() OVER (PARTITION BY DAYNAME(s.heure_entree) ORDER BY COUNT(*) DESC) AS rang_popularite
    
FROM stationnements s
LEFT JOIN paiements p ON s.id_stationnement = p.id_stationnement
WHERE s.heure_entree >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)
GROUP BY HOUR(s.heure_entree), DAYNAME(s.heure_entree)
ORDER BY jour_semaine, heure;

-- ============================================
-- VUE: v_zone_performance
-- Description: Performance détaillée par zone
-- ============================================
CREATE OR REPLACE VIEW v_zone_performance AS
SELECT 
    z.id_zone,
    z.nom_zone,
    z.capacite_totale,
    
    -- Occupation actuelle
    COUNT(CASE WHEN pp.statut = 'OCCUPEE' THEN 1 END) AS places_occupees,
    COUNT(CASE WHEN pp.statut = 'LIBRE' THEN 1 END) AS places_libres,
    
    -- Taux d'occupation
    ROUND((COUNT(CASE WHEN pp.statut = 'OCCUPEE' THEN 1 END) / z.capacite_totale) * 100, 2) AS taux_occupation,
    
    -- Revenus du jour par zone
    (SELECT COALESCE(SUM(p.montant_paye), 0)
     FROM stationnements s
     JOIN paiements p ON s.id_stationnement = p.id_stationnement
     JOIN places_parking pl ON s.id_place = pl.id_place
     WHERE pl.id_zone = z.id_zone
     AND DATE(p.date_paiement) = CURDATE()) AS revenus_jour,
    
    -- Nombre de véhicules du jour
    (SELECT COUNT(*)
     FROM stationnements s
     JOIN places_parking pl ON s.id_place = pl.id_place
     WHERE pl.id_zone = z.id_zone
     AND DATE(s.heure_entree) = CURDATE()) AS vehicules_jour,
    
    -- Score de performance (revenus / capacité)
    ROUND((SELECT COALESCE(SUM(p.montant_paye), 0)
           FROM stationnements s
           JOIN paiements p ON s.id_stationnement = p.id_stationnement
           JOIN places_parking pl ON s.id_place = pl.id_place
           WHERE pl.id_zone = z.id_zone
           AND DATE(p.date_paiement) = CURDATE()) / z.capacite_totale, 2) AS score_performance
    
FROM zones_parking z
LEFT JOIN places_parking pp ON z.id_zone = pp.id_zone
WHERE z.statut = 'ACTIVE'
GROUP BY z.id_zone, z.nom_zone, z.capacite_totale
ORDER BY score_performance DESC;

-- ============================================
-- VUE: v_hourly_revenue
-- Description: Revenus par heure pour graphiques
-- ============================================
CREATE OR REPLACE VIEW v_hourly_revenue AS
SELECT 
    HOUR(p.date_paiement) AS heure,
    DATE(p.date_paiement) AS date_paiement,
    SUM(p.montant_paye) AS revenus,
    COUNT(*) AS nombre_paiements,
    AVG(p.montant_paye) AS ticket_moyen
FROM paiements p
WHERE p.date_paiement >= DATE_SUB(NOW(), INTERVAL 24 HOUR)
GROUP BY HOUR(p.date_paiement), DATE(p.date_paiement)
ORDER BY date_paiement DESC, heure;

-- ============================================
-- INDEX OPTIMISÉS POUR PERFORMANCE
-- ============================================

-- Index pour requêtes de dashboard (si pas déjà existants)
CREATE INDEX IF NOT EXISTS idx_paiements_date ON paiements(date_paiement);
CREATE INDEX IF NOT EXISTS idx_stationnements_heure_entree ON stationnements(heure_entree);
CREATE INDEX IF NOT EXISTS idx_stationnements_heure_sortie ON stationnements(heure_sortie);
CREATE INDEX IF NOT EXISTS idx_stationnements_statut_date ON stationnements(statut, heure_entree);
CREATE INDEX IF NOT EXISTS idx_places_statut ON places_parking(statut);

-- ============================================
-- VÉRIFICATION
-- ============================================
SELECT 'Vues créées avec succès!' AS message;

-- Test des vues
SELECT * FROM v_dashboard_analytics;
SELECT * FROM v_revenue_trends LIMIT 10;
SELECT * FROM v_peak_hours_analysis LIMIT 10;
SELECT * FROM v_zone_performance;
SELECT * FROM v_hourly_revenue LIMIT 24;
