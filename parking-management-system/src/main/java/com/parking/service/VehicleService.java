package com.parking.service;

import com.parking.dao.impl.VehicleDAOImpl;
import com.parking.dao.impl.VehicleTypeDAOImpl;
import com.parking.model.Vehicle;
import com.parking.model.VehicleType;
import com.parking.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Service pour la gestion des véhicules
 * Point 5.3 du cahier des charges
 */
public class VehicleService {

    private static final Logger logger = LoggerFactory.getLogger(VehicleService.class);
    private final VehicleDAOImpl vehicleDAO = new VehicleDAOImpl();
    private final VehicleTypeDAOImpl typeDAO = new VehicleTypeDAOImpl();
    private final ActivityLogService logService = new ActivityLogService();

    /**
     * Récupère tous les types de véhicules
     */
    public List<VehicleType> getAllVehicleTypes() {
        return typeDAO.findAll();
    }

    /**
     * Enregistre un nouveau véhicule
     */
    public boolean registerVehicle(String immatriculation, int idType, String marque, String modele,
            String couleur, String proprietaireNom, String proprietaireTelephone) {
        if (immatriculation == null || immatriculation.trim().isEmpty()) {
            return false;
        }

        String trimmedImm = immatriculation.trim().toUpperCase();

        // Vérifier si l'immatriculation existe déjà
        if (vehicleDAO.findByImmatriculation(trimmedImm).isPresent()) {
            logger.warn("Tentative d'enregistrement véhicule avec immatriculation déjà existante : {}", trimmedImm);
            return false;
        }

        Vehicle newVehicle = Vehicle.builder()
                .immatriculation(trimmedImm)
                .idType(idType)
                .marque(marque)
                .modele(modele)
                .couleur(couleur)
                .proprietaireNom(proprietaireNom)
                .proprietaireTelephone(proprietaireTelephone)
                .dateEnregistrement(java.time.LocalDateTime.now())
                .build();

        vehicleDAO.save(newVehicle);
        if (newVehicle.getIdVehicule() == null) {
            logger.error("Échec de la sauvegarde du véhicule en base de données : {}", trimmedImm);
            return false;
        }

        logger.info("Véhicule enregistré avec ID {} : {}", newVehicle.getIdVehicule(), trimmedImm);
        logService.log("VEHICLE_REGISTER", "GESTION_VEHICULES",
                "Enregistrement véhicule " + trimmedImm + " par " + SessionManager.getCurrentUserInfo());

        return true;
    }

    /**
     * Recherche un véhicule par immatriculation exacte
     */
    public Vehicle findByImmatriculation(String immatriculation) {
        if (immatriculation == null || immatriculation.trim().isEmpty())
            return null;
        return vehicleDAO.findByImmatriculation(immatriculation.trim().toUpperCase()).orElse(null);
    }

    /**
     * Recherche partielle par immatriculation
     */
    public List<Vehicle> searchVehicles(String search) {
        if (search == null || search.trim().isEmpty())
            return List.of();
        return vehicleDAO.searchByImmatriculation(search.trim().toUpperCase());
    }
}