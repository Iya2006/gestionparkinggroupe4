package com.parking.dao.interfaces;

import com.parking.model.Tariff;

import java.util.List;
import java.util.Optional;

public interface TariffDAO extends GenericDAO<Tariff, Integer> {
    List<Tariff> findActiveByVehicleType(int idTypeVehicule);
    Optional<Tariff> findBestTariff(int idTypeVehicule, int dureeMinutes);
}