package com.parking.service;

import com.parking.dao.impl.ZoneDAOImpl;
import com.parking.dao.impl.ParkingSpotDAOImpl;
import com.parking.model.Zone;
import com.parking.model.ParkingSpot;

import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des places et zones
 * Point 5.4 du cahier des charges
 */
public class ParkingService {

    private final ZoneDAOImpl zoneDAO = new ZoneDAOImpl();
    private final ParkingSpotDAOImpl spotDAO = new ParkingSpotDAOImpl();
    private final ActivityLogService logService = new ActivityLogService();

    /**
     * Récupère toutes les zones avec statistiques (libres/occupées)
     */
    public List<Zone> getAllZonesWithStats() {
        return zoneDAO.findAllWithStats();
    }

    /**
     * Trouve la première place libre pour attribution automatique
     */
    public Optional<ParkingSpot> findFirstFreeSpot() {
        return spotDAO.findFirstFreeSpot();
    }

    /**
     * Met à jour le statut d'une place (utilisé par les triggers dans BD, mais on
     * peut forcer)
     */
    public void updateSpotStatus(int idPlace, String newStatus) {
        Optional<ParkingSpot> spot = spotDAO.findById(idPlace);
        if (spot.isPresent()) {
            ParkingSpot s = spot.get();
            s.setStatut(newStatus);
            spotDAO.update(s);
        }
        logService.log("SPOT_STATUS_UPDATE", "GESTION_PLACES",
                "Place ID " + idPlace + " passée à " + newStatus);

        // Notifier l'interface graphique
        com.parking.util.EventBus.publish(com.parking.util.EventBus.EventType.STATS_UPDATED);
    }
}