package com.parking.service;

import com.parking.dao.impl.ParkingSessionDAOImpl;
import com.parking.model.ParkingSession;
import com.parking.model.ParkingSpot;
import com.parking.model.Vehicle;
import com.parking.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Service pour la gestion des entrées et sorties (point 5.5)
 */
public class ParkingEntryExitService {

    private static final Logger logger = LoggerFactory.getLogger(ParkingEntryExitService.class);
    private final ParkingSessionDAOImpl sessionDAO = new ParkingSessionDAOImpl();
    private final ParkingService parkingService = new ParkingService();
    private final VehicleService vehicleService = new VehicleService();
    private final ActivityLogService logService = new ActivityLogService();

    /**
     * Enregistrement entrée véhicule
     * 
     * @param immatriculation Immatriculation
     * @return La session créée si succès, sinon empty
     */
    public Optional<ParkingSession> registerEntry(String immatriculation, String vehicleTypeName, String marque,
            String modele,
            String couleur, String proprietaireNom, String proprietaireTelephone) {
        if (immatriculation == null || immatriculation.trim().isEmpty()) {
            throw new RuntimeException("Le numéro de plaque est requis.");
        }

        String trimmedImm = immatriculation.trim().toUpperCase();

        // Vérifier si véhicule déjà en parking
        if (sessionDAO.findActiveByPlate(trimmedImm).isPresent()) {
            logger.warn("Véhicule déjà en parking : {}", trimmedImm);
            throw new RuntimeException(
                    "Le véhicule " + trimmedImm + " est déjà enregistré dans le parking (Session active).");
        }

        // Trouver ou créer le véhicule
        Vehicle vehicle = vehicleService.findByImmatriculation(trimmedImm);
        if (vehicle == null) {
            logger.info("Enregistrement du véhicule : {}", trimmedImm);
            // Recherche de l'ID du type par son nom
            int idType = vehicleService.getAllVehicleTypes().stream()
                    .filter(t -> t.getNomType().equalsIgnoreCase(vehicleTypeName))
                    .map(com.parking.model.VehicleType::getIdType)
                    .findFirst().orElse(1); // Défaut à 1 (souvent Voiture)

            vehicleService.registerVehicle(trimmedImm, idType, marque, modele, couleur, proprietaireNom,
                    proprietaireTelephone);
            vehicle = vehicleService.findByImmatriculation(trimmedImm);
        }

        if (vehicle == null) {
            logger.error("Impossible de créer/trouver le véhicule : {}", trimmedImm);
            throw new RuntimeException("Erreur : Impossible d'enregistrer le véhicule en base de données.");
        }

        // Trouver une place libre
        Optional<ParkingSpot> freeSpot = parkingService.findFirstFreeSpot();
        if (freeSpot.isEmpty()) {
            logger.warn("Aucune place libre disponible");
            throw new RuntimeException("Aucune place libre n'est disponible actuellement.");
        }

        int agentId = 1; // Admin par défaut pour les tests/dev
        if (com.parking.util.SessionManager.isLoggedIn()) {
            agentId = com.parking.util.SessionManager.getCurrentUser().getIdUtilisateur();
        }

        // Créer la session avec les objets complets pour éviter d'avoir à refaire une
        // requête
        ParkingSession session = ParkingSession.builder()
                .idVehicule(vehicle.getIdVehicule())
                .vehicule(vehicle)
                .idPlace(freeSpot.get().getIdPlace())
                .place(freeSpot.get())
                .idAgentEntree(agentId)
                .statut("EN_COURS")
                // On met l'heure actuelle pour l'affichage immédiat, même si la BD mettra son
                // propre timestamp
                .heureEntree(java.time.LocalDateTime.now())
                .build();

        boolean success = sessionDAO.startSession(session);
        if (success) {
            logService.log("VEHICLE_ENTRY", "GESTION_ENTREES_SORTIES",
                    "Entrée véhicule " + trimmedImm + " - Place " + freeSpot.get().getNumeroPlace() + " par "
                            + (com.parking.util.SessionManager.isLoggedIn()
                                    ? com.parking.util.SessionManager.getCurrentUserInfo()
                                    : "Système (Admin)"));
            // Notifier l'interface graphique (Mise à jour Places)
            com.parking.util.EventBus.publish(com.parking.util.EventBus.EventType.STATS_UPDATED);
            return Optional.of(session);
        } else {
            logger.error("Échec de startSession dans la base de données pour : {}", trimmedImm);
            throw new RuntimeException(
                    "Erreur technique : Échec de l'enregistrement de la session en base de données.");
        }
    }

    /**
     * Enregistrement sortie véhicule
     * 
     * @param immatriculation Immatriculation
     * @return Session terminée ou null
     */
    /**
     * Enregistrement sortie véhicule (Par Plaque)
     * 
     * @param immatriculation Immatriculation
     * @return Session terminée ou null
     */
    public Optional<ParkingSession> registerExit(String immatriculation) {
        String trimmedImm = immatriculation.trim().toUpperCase();

        Optional<ParkingSession> sessionOpt = sessionDAO.findActiveByPlate(trimmedImm);
        if (sessionOpt.isEmpty()) {
            logger.warn("Aucun véhicule en cours pour sortie : {}", trimmedImm);
            return Optional.empty();
        }

        return processExit(sessionOpt.get());
    }

    /**
     * Enregistrement sortie véhicule (Par ID Session) - PLUS ROBUSTE
     * 
     * @param sessionId ID de la session
     * @return Session terminée ou null
     */
    public Optional<ParkingSession> registerExit(int sessionId) {
        Optional<ParkingSession> sessionOpt = sessionDAO.findById(sessionId);
        if (sessionOpt.isEmpty()) {
            logger.warn("Aucune session trouvée pour ID : {}", sessionId);
            return Optional.empty();
        }

        return processExit(sessionOpt.get());
    }

    private Optional<ParkingSession> processExit(ParkingSession session) {
        int agentId = 1; // Admin par défaut
        if (com.parking.util.SessionManager.isLoggedIn()) {
            agentId = com.parking.util.SessionManager.getCurrentUser().getIdUtilisateur();
        }

        boolean success = sessionDAO.endSession(session.getIdStationnement(), agentId);

        if (success) {
            logService.log("VEHICLE_EXIT", "GESTION_ENTREES_SORTIES",
                    "Sortie véhicule " + session.getVehicule().getImmatriculation() + " par "
                            + (com.parking.util.SessionManager.isLoggedIn() ? SessionManager.getCurrentUserInfo()
                                    : "Système (Admin)"));
            // Notifier l'interface graphique (Mise à jour Places)
            com.parking.util.EventBus.publish(com.parking.util.EventBus.EventType.STATS_UPDATED);
            return Optional.of(session);
        }
        return Optional.empty();
    }
}