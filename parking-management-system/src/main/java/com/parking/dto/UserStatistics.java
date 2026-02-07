package com.parking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO pour les statistiques des utilisateurs
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserStatistics {
    private int totalUsers;
    private int activeUsers;
    private int inactiveUsers;
    private int suspendedUsers;
    private int usersCreatedThisMonth;
    private Map<String, Integer> usersByRole;
    private Map<String, LocalDateTime> recentLogins;

    public double getActivePercentage() {
        if (totalUsers == 0)
            return 0;
        return (activeUsers * 100.0) / totalUsers;
    }
}
