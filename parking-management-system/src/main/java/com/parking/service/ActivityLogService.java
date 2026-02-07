package com.parking.service;

import com.parking.dao.impl.ActivityLogDAOImpl;
import com.parking.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service pour journaliser toutes les actions importantes de l'application
 */
public class ActivityLogService {

    private static final Logger logger = LoggerFactory.getLogger(ActivityLogService.class);
    private final ActivityLogDAOImpl activityLogDAO = new ActivityLogDAOImpl();

    /**
     * Journalise une action
     * @param action ex: "LOGIN_SUCCESS", "VEHICLE_ENTRY", "PAYMENT_COMPLETED"
     * @param module ex: "AUTH", "PARKING", "PAYMENT"
     * @param description Détails optionnels
     */
    public void log(String action, String module, String description) {
        Integer userId = SessionManager.isLoggedIn() ? 
            SessionManager.getCurrentUser().getIdUtilisateur() : null;

        activityLogDAO.logAction(userId, action, module, description, "localhost");
        logger.info("LOG [User:{}] {} - {} : {}", userId, action, module, description);
    }

    public void log(String action, String module) {
        log(action, module, null);
    }
}