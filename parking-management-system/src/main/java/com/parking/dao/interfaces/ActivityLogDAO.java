package com.parking.dao.interfaces;

import com.parking.model.ActivityLog;

public interface ActivityLogDAO extends GenericDAO<ActivityLog, Long> {
    void logAction(Integer userId, String action, String module, String description, String ipAddress);
}