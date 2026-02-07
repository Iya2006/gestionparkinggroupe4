package com.parking.dao.interfaces;

import com.parking.model.Zone;

import java.util.List;

public interface ZoneDAO extends GenericDAO<Zone, Integer> {
    List<Zone> findAllWithStats(); // Avec places libres/occupées calculées
}