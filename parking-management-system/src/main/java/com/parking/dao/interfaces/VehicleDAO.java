package com.parking.dao.interfaces;

import com.parking.model.Vehicle;

import java.util.List;
import java.util.Optional;

public interface VehicleDAO extends GenericDAO<Vehicle, Integer> {
    Optional<Vehicle> findByImmatriculation(String immatriculation);
    List<Vehicle> searchByImmatriculation(String search);
}