package com.parking.service;

import com.parking.dto.*;
import com.parking.dao.impl.ParkingSessionDAOImpl;
import com.parking.dao.impl.TariffDAOImpl;
import com.parking.model.ParkingSession;
import com.parking.model.Tariff;
import com.parking.util.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Service principal pour les statistiques du dashboard
 * Gère les filtres de période et les statistiques avancées
 */
public class DashboardService {

    private static final Logger logger = LoggerFactory.getLogger(DashboardService.class);
    private final ParkingSessionDAOImpl sessionDAO = new ParkingSessionDAOImpl();
    private final TariffDAOImpl tariffDAO = new TariffDAOImpl();

    /**
     * Récupère les statistiques pour une période donnée
     */
    public PeriodStats getPeriodStats(LocalDate startDate, LocalDate endDate) {
        try {
            List<ParkingSession> sessions = getSessionsForPeriod(startDate, endDate);

            // Calculs de base
            double totalRevenue = calculateTotalRevenue(sessions);
            int totalVehicles = sessions.size();
            double averageDuration = calculateAverageDuration(sessions);
            double occupationRate = calculateOccupationRate(startDate, endDate);

            // Comparaison avec période précédente
            long daysDiff = ChronoUnit.DAYS.between(startDate, endDate);
            LocalDate prevStart = startDate.minusDays(daysDiff + 1);
            LocalDate prevEnd = startDate.minusDays(1);

            List<ParkingSession> prevSessions = getSessionsForPeriod(prevStart, prevEnd);
            double prevRevenue = calculateTotalRevenue(prevSessions);
            int prevVehicles = prevSessions.size();

            double revenueChange = prevRevenue == 0 ? 0 : ((totalRevenue - prevRevenue) / prevRevenue) * 100;
            int vehiclesChange = totalVehicles - prevVehicles;

            // Statistiques additionnelles
            int peakHour = calculatePeakHour(sessions);
            String mostCommonType = getMostCommonVehicleType(sessions);

            return PeriodStats.builder()
                    .totalRevenue(totalRevenue)
                    .totalVehicles(totalVehicles)
                    .averageDuration(averageDuration)
                    .occupationRate(occupationRate)
                    .revenueChange(revenueChange)
                    .vehiclesChange(vehiclesChange)
                    .revenueTrend(PeriodStats.calculateTrend(revenueChange))
                    .vehiclesTrend(PeriodStats.calculateTrend(vehiclesChange))
                    .peakHour(peakHour)
                    .mostCommonVehicleType(mostCommonType)
                    .build();
        } catch (Exception e) {
            logger.error("Erreur lors du calcul des statistiques de période", e);
            return PeriodStats.builder().build();
        }
    }

    /**
     * Récupère les données de revenus par jour pour les graphiques
     */
    public List<RevenueDataPoint> getRevenueByDay(LocalDate startDate, LocalDate endDate) {
        List<RevenueDataPoint> dataPoints = new ArrayList<>();

        try {
            LocalDate currentDate = startDate;
            while (!currentDate.isAfter(endDate)) {
                List<ParkingSession> daySessions = sessionDAO.findFinishedSessionsByDate(currentDate);
                double revenue = calculateTotalRevenue(daySessions);

                dataPoints.add(RevenueDataPoint.builder()
                        .date(currentDate)
                        .revenue(revenue)
                        .vehicleCount(daySessions.size())
                        .build());

                currentDate = currentDate.plusDays(1);
            }
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des revenus par jour", e);
        }

        return dataPoints;
    }

    /**
     * Récupère tous les véhicules actuellement garés avec calcul EN TEMPS RÉEL du
     * montant dû (NOUVEAU: Utilise PricingEngine avec système de paliers)
     * Cette méthode est appelée régulièrement pour mettre à jour l'affichage
     */
    public List<ActiveVehicleSession> getActiveVehiclesWithRealTimePrice() {
        List<ActiveVehicleSession> activeSessions = new ArrayList<>();

        // Initialiser le moteur de tarification professionnel
        com.parking.service.PricingEngine pricingEngine = new com.parking.service.PricingEngine();
        // DAO pour récupérer les infos de paliers
        com.parking.dao.impl.PricingTierDAOImpl tierDAO = new com.parking.dao.impl.PricingTierDAOImpl();

        // Utilisation de TIMESTAMPDIFF pour calculer la durée côté serveur (évite les
        // problèmes de fuseau horaire)
        String query = "SELECT s.id_stationnement, s.heure_entree, " +
                "v.immatriculation, tv.nom_type, tv.id_type, " +
                "p.numero_place, z.nom_zone, " +
                "TIMESTAMPDIFF(MINUTE, s.heure_entree, CURRENT_TIMESTAMP) as duree_minutes_db " +
                "FROM stationnements s " +
                "INNER JOIN vehicules v ON s.id_vehicule = v.id_vehicule " +
                "INNER JOIN types_vehicules tv ON v.id_type = tv.id_type " +
                "INNER JOIN places_parking p ON s.id_place = p.id_place " +
                "INNER JOIN zones_parking z ON p.id_zone = z.id_zone " +
                "WHERE s.statut = 'EN_COURS' " +
                "ORDER BY s.heure_entree ASC";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(query);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int idStationnement = rs.getInt("id_stationnement");
                java.sql.Timestamp entreeTimestamp = rs.getTimestamp("heure_entree");
                java.time.LocalDateTime heureEntree = entreeTimestamp.toLocalDateTime();

                // Récupérer la durée calculée par la DB (fiable)
                long minutesEcoulees = rs.getLong("duree_minutes_db");

                // Sécurité : pas de durée négative
                if (minutesEcoulees < 0)
                    minutesEcoulees = 0;

                int idType = rs.getInt("id_type");

                // ✨ NOUVEAU: Calculer le montant avec le PricingEngine professionnel
                java.math.BigDecimal montantBD = pricingEngine.calculatePrice(idType, (int) minutesEcoulees);
                double montantActuel = montantBD.doubleValue();

                // Récupérer le tarif de base pour affichage (premier palier actif)
                java.util.List<com.parking.model.PricingTier> tiers = tierDAO.findActiveByVehicleType(idType);
                double tarifBase = 0.0;

                if (!tiers.isEmpty()) {
                    // On prend le montant du premier palier comme "tarif de base" indicatif
                    tarifBase = tiers.get(0).getRateAmount().doubleValue();
                }

                ActiveVehicleSession session = ActiveVehicleSession.builder()
                        .idStationnement(idStationnement)
                        .immatriculation(rs.getString("immatriculation"))
                        .typeVehicule(rs.getString("nom_type"))
                        .numeroPlace(rs.getString("numero_place"))
                        .nomZone(rs.getString("nom_zone"))
                        .heureEntree(heureEntree)
                        .dureeMinutes((int) minutesEcoulees)
                        .montantActuel(montantActuel)
                        .tarifHoraire(tarifBase) // On affiche le tarif du 1er palier à titre indicatif
                        .build();

                activeSessions.add(session);
            }

            logger.debug("✅ Récupéré {} véhicules actifs avec calcul PricingEngine", activeSessions.size());

        } catch (Exception e) {
            logger.error("❌ Erreur lors de la récupération des véhicules actifs", e);
        }

        return activeSessions;
    }

    /**
     * Récupère l'occupation par zone
     */
    public List<ZoneOccupation> getOccupationByZone() {
        List<ZoneOccupation> occupations = new ArrayList<>();

        String query = "SELECT z.nom_zone, z.capacite_totale, " +
                "COUNT(CASE WHEN p.statut = 'OCCUPE' THEN 1 END) as occupees " +
                "FROM zones_parking z " +
                "LEFT JOIN places_parking p ON z.id_zone = p.id_zone " +
                "GROUP BY z.id_zone, z.nom_zone, z.capacite_totale";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(query);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String zoneName = rs.getString("nom_zone");
                int totalSpots = rs.getInt("capacite_totale");
                int occupiedSpots = rs.getInt("occupees");
                int freeSpots = totalSpots - occupiedSpots;

                occupations.add(ZoneOccupation.builder()
                        .zoneName(zoneName)
                        .totalSpots(totalSpots)
                        .occupiedSpots(occupiedSpots)
                        .freeSpots(freeSpots)
                        .build());
            }
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération de l'occupation par zone", e);
        }

        return occupations;
    }

    /**
     * Récupère la distribution des véhicules par type
     */
    public Map<String, Integer> getVehicleTypeDistribution(LocalDate startDate, LocalDate endDate) {
        Map<String, Integer> distribution = new HashMap<>();

        String query = "SELECT tv.nom_type, COUNT(*) as count " +
                "FROM stationnements s " +
                "JOIN vehicules v ON s.id_vehicule = v.id_vehicule " +
                "JOIN types_vehicules tv ON v.id_type = tv.id_type " +
                "WHERE DATE(s.heure_entree) BETWEEN ? AND ? " +
                "GROUP BY tv.nom_type";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setObject(1, startDate);
            ps.setObject(2, endDate);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    distribution.put(rs.getString("nom_type"), rs.getInt("count"));
                }
            }
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération de la distribution par type", e);
        }

        return distribution;
    }

    /**
     * Récupère les statistiques du dashboard en temps réel
     */
    public DashboardStats getDashboardStats() {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement("SELECT * FROM v_dashboard_stats");
                ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                DashboardStats stats = DashboardStats.builder()
                        .placesLibres(rs.getLong("places_libres"))
                        .placesOccupees(rs.getLong("places_occupees"))
                        .vehiculesActuels(rs.getLong("vehicules_actuels"))
                        .recettesJour(rs.getDouble("recettes_jour"))
                        .entreesJour(rs.getLong("entrees_jour"))
                        .build();

                // Ajouter statistiques avancées
                stats.setAverageDuration(calculateAverageDuration(
                        sessionDAO.findFinishedSessionsByDate(LocalDate.now())));
                stats.setPeakHour(calculatePeakHour(
                        sessionDAO.findFinishedSessionsByDate(LocalDate.now())));
                stats.setVehiclesByType(getVehicleTypeDistribution(LocalDate.now(), LocalDate.now()));

                return stats;
            }
        } catch (Exception e) {
            logger.error("Erreur chargement stats dashboard", e);
        }
        return DashboardStats.builder().build();
    }

    public java.util.List<ParkingSession> getDetailedSessions(LocalDate startDate, LocalDate endDate) {
        return sessionDAO.findSessionsByDateRange(startDate, endDate);
    }

    // ==================== Méthodes privées ====================

    private List<ParkingSession> getSessionsForPeriod(LocalDate startDate, LocalDate endDate) {
        // Optimisation: Utiliser la méthode de recherche par plage de dates du DAO
        // qui est maintenant capable de récupérer toutes les données nécessaires (y
        // compris les zones)
        return sessionDAO.findSessionsByDateRange(startDate, endDate);
    }

    private double calculateTotalRevenue(List<ParkingSession> sessions) {
        double total = 0.0;

        for (ParkingSession session : sessions) {
            if (session.getDureeMinutes() == null || session.getVehicule() == null) {
                continue;
            }

            int minutes = session.getDureeMinutes();
            int idType = session.getVehicule().getIdType();
            total += calculatePrice(idType, minutes);
        }

        return total;
    }

    /**
     * Calcule le prix basé sur le tarif (utilisé pour facturation finale)
     * Arrondit vers le haut par heure complète
     */
    public double calculatePrice(int idType, int minutes) {
        Optional<Tariff> tariffOpt = tariffDAO.findBestTariff(idType, minutes);

        if (tariffOpt.isPresent()) {
            Tariff t = tariffOpt.get();
            if ("HORAIRE".equalsIgnoreCase(t.getTypeTarif())) {
                double hours = Math.ceil(minutes / 60.0);
                return hours * t.getMontant().doubleValue();
            } else {
                return t.getMontant().doubleValue();
            }
        }
        return 0.0;
    }

    private double calculateAverageDuration(List<ParkingSession> sessions) {
        if (sessions.isEmpty())
            return 0.0;

        int totalMinutes = sessions.stream()
                .filter(s -> s.getDureeMinutes() != null)
                .mapToInt(ParkingSession::getDureeMinutes)
                .sum();

        long validSessions = sessions.stream()
                .filter(s -> s.getDureeMinutes() != null)
                .count();

        return validSessions == 0 ? 0.0 : (double) totalMinutes / validSessions;
    }

    private double calculateOccupationRate(LocalDate startDate, LocalDate endDate) {
        // Calcul simplifié: moyenne du taux d'occupation sur la période
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                        "SELECT AVG(CASE WHEN statut = 'OCCUPEE' THEN 1 ELSE 0 END) * 100 as rate " +
                                "FROM places_parking")) {

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("rate");
                }
            }
        } catch (Exception e) {
            logger.error("Erreur calcul taux d'occupation", e);
        }
        return 0.0;
    }

    private int calculatePeakHour(List<ParkingSession> sessions) {
        Map<Integer, Integer> hourCounts = new HashMap<>();

        for (ParkingSession session : sessions) {
            if (session.getHeureEntree() != null) {
                int hour = session.getHeureEntree().getHour();
                hourCounts.put(hour, hourCounts.getOrDefault(hour, 0) + 1);
            }
        }

        return hourCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(12); // Par défaut midi
    }

    private String getMostCommonVehicleType(List<ParkingSession> sessions) {
        Map<String, Integer> typeCounts = new HashMap<>();

        for (ParkingSession session : sessions) {
            if (session.getVehicule() != null && session.getVehicule().getType() != null) {
                String type = session.getVehicule().getType().getNomType();
                typeCounts.put(type, typeCounts.getOrDefault(type, 0) + 1);
            }
        }

        return typeCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");
    }

    /**
     * Récupère les revenus par heure pour les dernières 24 heures
     * Utilisé pour les graphiques de revenus horaires
     */
    public List<HourlyRevenueData> getHourlyRevenue() {
        List<HourlyRevenueData> hourlyData = new ArrayList<>();

        String query = "SELECT * FROM v_hourly_revenue ORDER BY date_paiement DESC, heure";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(query);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hourlyData.add(HourlyRevenueData.builder()
                        .hour(rs.getInt("heure"))
                        .revenue(rs.getDouble("revenus"))
                        .paymentCount(rs.getInt("nombre_paiements"))
                        .averageTicket(rs.getDouble("ticket_moyen"))
                        .build());
            }
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des revenus horaires", e);
        }

        return hourlyData;
    }

    /**
     * Récupère la comparaison hebdomadaire
     * Compare la semaine actuelle avec la semaine précédente
     */
    public WeeklyComparison getWeeklyComparison() {
        try {
            // Semaine actuelle
            LocalDate startOfWeek = LocalDate.now().minusDays(LocalDate.now().getDayOfWeek().getValue() - 1);
            LocalDate endOfWeek = LocalDate.now();

            List<ParkingSession> currentWeekSessions = getSessionsForPeriod(startOfWeek, endOfWeek);
            double currentRevenue = calculateTotalRevenue(currentWeekSessions);
            int currentVehicles = currentWeekSessions.size();

            // Semaine précédente
            LocalDate prevStartOfWeek = startOfWeek.minusDays(7);
            LocalDate prevEndOfWeek = startOfWeek.minusDays(1);

            List<ParkingSession> prevWeekSessions = getSessionsForPeriod(prevStartOfWeek, prevEndOfWeek);
            double prevRevenue = calculateTotalRevenue(prevWeekSessions);
            int prevVehicles = prevWeekSessions.size();

            return WeeklyComparison.builder()
                    .currentWeekRevenue(currentRevenue)
                    .previousWeekRevenue(prevRevenue)
                    .currentWeekVehicles(currentVehicles)
                    .previousWeekVehicles(prevVehicles)
                    .build();

        } catch (Exception e) {
            logger.error("Erreur lors de la comparaison hebdomadaire", e);
            return WeeklyComparison.builder()
                    .currentWeekRevenue(0)
                    .previousWeekRevenue(0)
                    .currentWeekVehicles(0)
                    .previousWeekVehicles(0)
                    .build();
        }
    }

    /**
     * Récupère les zones les plus performantes
     * Classées par score de performance
     */
    public List<ZonePerformance> getTopPerformingZones() {
        List<ZonePerformance> zones = new ArrayList<>();

        String query = "SELECT * FROM v_zone_performance ORDER BY score_performance DESC";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(query);
                ResultSet rs = ps.executeQuery()) {

            int rank = 1;
            while (rs.next()) {
                zones.add(ZonePerformance.builder()
                        .zoneId(rs.getInt("id_zone"))
                        .zoneName(rs.getString("nom_zone"))
                        .totalCapacity(rs.getInt("capacite_totale"))
                        .occupiedSpots(rs.getInt("places_occupees"))
                        .freeSpots(rs.getInt("places_libres"))
                        .occupationRate(rs.getDouble("taux_occupation"))
                        .dailyRevenue(rs.getDouble("revenus_jour"))
                        .dailyVehicles(rs.getInt("vehicules_jour"))
                        .performanceScore(rs.getDouble("score_performance"))
                        .rank(rank++)
                        .build());
            }
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des zones performantes", e);
        }

        return zones;
    }

    /**
     * Récupère les statistiques complètes depuis la vue v_dashboard_analytics
     * Version optimisée avec une seule requête
     */
    public DashboardStats getEnhancedDashboardStats() {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement("SELECT * FROM v_dashboard_analytics");
                ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return DashboardStats.builder()
                        .placesLibres(rs.getLong("places_libres"))
                        .placesOccupees(rs.getLong("places_occupees"))
                        .vehiculesActuels(rs.getLong("vehicules_actuels"))
                        .recettesJour(rs.getDouble("recettes_jour"))
                        .entreesJour(rs.getLong("entrees_jour"))
                        .build();
            }
        } catch (Exception e) {
            logger.error("Erreur chargement stats dashboard améliorées", e);
        }
        return DashboardStats.builder().build();
    }

    /**
     * Récupère les revenus par heure pour la période donnée (Basé sur les sessions
     * terminées)
     */
    public List<HourlyRevenueData> getHourlyRevenue(LocalDate startDate, LocalDate endDate) {
        List<HourlyRevenueData> hourlyData = new ArrayList<>();
        Map<Integer, Double> revenueByHour = new HashMap<>(); // Heure (0-23) -> Revenus
        Map<Integer, Integer> countByHour = new HashMap<>();

        try {
            List<ParkingSession> sessions = getSessionsForPeriod(startDate, endDate);

            for (ParkingSession session : sessions) {
                if (session.getHeureSortie() != null) {
                    int hour = session.getHeureSortie().getHour();
                    double price = 0.0;
                    if (session.getVehicule() != null && session.getDureeMinutes() != null) {
                        price = calculatePrice(session.getVehicule().getIdType(), session.getDureeMinutes());
                    }
                    revenueByHour.merge(hour, price, Double::sum);
                    countByHour.merge(hour, 1, Integer::sum);
                }
            }

            for (int i = 0; i < 24; i++) {
                double revenue = revenueByHour.getOrDefault(i, 0.0);
                int count = countByHour.getOrDefault(i, 0);
                double avg = count > 0 ? revenue / count : 0.0;

                hourlyData.add(HourlyRevenueData.builder()
                        .hour(i)
                        .revenue(revenue)
                        .paymentCount(count)
                        .averageTicket(avg)
                        .build());
            }
        } catch (Exception e) {
            logger.error("Erreur calcul revenus horaires dynamiques", e);
        }
        return hourlyData;
    }

    /**
     * Récupère l'occupation par zone pour la période (Volume total si historique,
     * État actuel si aujourd'hui)
     */
    public List<ZoneOccupation> getOccupationByZone(LocalDate startDate, LocalDate endDate) {
        // Si c'est aujourd'hui, on retourne l'état actuel (Temps réel)
        if (startDate.equals(LocalDate.now()) && endDate.equals(LocalDate.now())) {
            return getOccupationByZone();
        }

        // Sinon, on retourne le volume total de sessions par zone
        List<ZoneOccupation> occupations = new ArrayList<>();
        String query = "SELECT z.nom_zone, z.capacite_totale, COUNT(s.id_stationnement) as volume " +
                "FROM zones_parking z " +
                "LEFT JOIN places_parking p ON z.id_zone = p.id_zone " +
                "LEFT JOIN stationnements s ON p.id_place = s.id_place " +
                "WHERE DATE(s.heure_entree) BETWEEN ? AND ? " +
                "GROUP BY z.id_zone, z.nom_zone, z.capacite_totale";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setDate(1, java.sql.Date.valueOf(startDate));
            ps.setDate(2, java.sql.Date.valueOf(endDate));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    occupations.add(ZoneOccupation.builder()
                            .zoneName(rs.getString("nom_zone"))
                            .totalSpots(rs.getInt("capacite_totale"))
                            .occupiedSpots(rs.getInt("volume")) // On utilise occupiedSpots pour stocker le volume
                            .freeSpots(0) // Pas de sens pour l'historique
                            .build());
                }
            }
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération du volume par zone", e);
        }
        return occupations;
    }

}
