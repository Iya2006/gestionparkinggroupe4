package com.parking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * DTO pour l'historique des modifications de tarifs
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TariffHistory {
    private LocalDateTime dateModification;
    private String tariffName;
    private String action; // CREATION, MODIFICATION, SUPPRESSION, ACTIVATION, DESACTIVATION
    private String userName;
    private String details;
    private String module;

    public String getFormattedDate() {
        if (dateModification == null)
            return "";
        return dateModification.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public String getActionIcon() {
        if (action == null)
            return "📝";
        switch (action.toUpperCase()) {
            case "CREATION":
                return "➕";
            case "MODIFICATION":
                return "✏️";
            case "SUPPRESSION":
                return "🗑️";
            case "ACTIVATION":
                return "✅";
            case "DESACTIVATION":
                return "❌";
            default:
                return "📝";
        }
    }

    public String getActionColor() {
        if (action == null)
            return "#6c757d";
        switch (action.toUpperCase()) {
            case "CREATION":
                return "#10b981";
            case "MODIFICATION":
                return "#3b82f6";
            case "SUPPRESSION":
                return "#ef4444";
            case "ACTIVATION":
                return "#10b981";
            case "DESACTIVATION":
                return "#f59e0b";
            default:
                return "#6c757d";
        }
    }
}
