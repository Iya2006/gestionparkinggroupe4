package com.parking.dao.interfaces;

import com.parking.model.ParkingSession;

import java.util.Optional;

public interface ParkingSessionDAO extends GenericDAO<ParkingSession, Integer> {
    Optional<ParkingSession> findActiveByVehicle(int idVehicule);
    Optional<ParkingSession> findActiveByPlate(String immatriculation);
    boolean startSession(ParkingSession session);
    boolean endSession(int idStationnement, int idAgentSortie);
}