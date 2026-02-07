package com.parking.dao.interfaces;

import com.parking.model.VehicleType;

import java.util.List;

public interface VehicleTypeDAO extends GenericDAO<VehicleType, Integer> {
    List<VehicleType> findAll();
}