package com.parking.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Bus d'événements simple pour la communication entre contrôleurs
 * IMPORTANT: Évite les abonnements multiples pour prévenir les fuites mémoire
 */
public class EventBus {

    private static final Logger logger = LoggerFactory.getLogger(EventBus.class);

    public enum EventType {
        STATS_UPDATED,
        SESSION_ENDED,
        VEHICLE_AT_GATE
    }

    private static final Map<EventType, List<Consumer<Object>>> subscribers = new HashMap<>();

    /**
     * S'abonner à un événement (évite les doublons automatiquement)
     */
    public static synchronized void subscribe(EventType type, Consumer<Object> action) {
        List<Consumer<Object>> subs = subscribers.computeIfAbsent(type, k -> new ArrayList<>());

        // Éviter les abonnements en double
        if (!subs.contains(action)) {
            subs.add(action);
            logger.debug("Nouvel abonné pour {}: total = {}", type, subs.size());
        } else {
            logger.warn("Abonnement en double évité pour {}", type);
        }
    }

    /**
     * Se désabonner d'un événement
     */
    public static synchronized void unsubscribe(EventType type, Consumer<Object> action) {
        if (subscribers.containsKey(type)) {
            subscribers.get(type).remove(action);
            logger.debug("Désabonnement de {}: restant = {}", type, subscribers.get(type).size());
        }
    }

    /**
     * Se désabonner de TOUS les événements (utile pour le nettoyage)
     */
    public static synchronized void unsubscribeAll(Consumer<Object> action) {
        for (EventType type : EventType.values()) {
            unsubscribe(type, action);
        }
    }

    /**
     * Publier un événement
     */
    public static synchronized void publish(EventType type, Object data) {
        if (subscribers.containsKey(type)) {
            List<Consumer<Object>> subs = subscribers.get(type);
            logger.debug("Publication de {} à {} abonnés", type, subs.size());

            for (Consumer<Object> subscriber : new ArrayList<>(subs)) { // Copie pour éviter
                                                                        // ConcurrentModificationException
                try {
                    subscriber.accept(data);
                } catch (Exception e) {
                    logger.error("Erreur lors de la notification d'un abonné pour {}", type, e);
                }
            }
        }
    }

    public static void publish(EventType type) {
        publish(type, null);
    }

    /**
     * Obtenir le nombre d'abonnés (pour debug)
     */
    public static synchronized int getSubscriberCount(EventType type) {
        return subscribers.containsKey(type) ? subscribers.get(type).size() : 0;
    }
}
