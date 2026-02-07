package com.parking.dao.interfaces;

import com.parking.model.ParkingSpot;

import java.util.List;
import java.util.Optional;

public interface ParkingSpotDAO extends GenericDAO<ParkingSpot, Integer> {
    List<ParkingSpot> findFreeSpots(); // Places libres
    Optional<ParkingSpot> findFirstFreeSpot(); // Pour attribution automatique
    List<ParkingSpot> findByZone(int idZone);
}