package com.parking.dao.interfaces;

import com.parking.model.User;

import java.util.Optional;

public interface UserDAO extends GenericDAO<User, Integer> {
    Optional<User> findByIdentifiant(String identifiant);
    boolean updateLastLogin(int userId);
    boolean changePassword(int userId, String newHashedPassword);
}