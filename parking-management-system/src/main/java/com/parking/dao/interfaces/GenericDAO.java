package com.parking.dao.interfaces;

import java.util.List;
import java.util.Optional;

/**
 * Interface générique pour les opérations CRUD de base
 * @param <T> Type de l'entité
 * @param <ID> Type de la clé primaire
 */
public interface GenericDAO<T, ID> {

    /** Récupère une entité par son ID */
    Optional<T> findById(ID id);

    /** Récupère toutes les entités */
    List<T> findAll();

    /** Sauvegarde ou met à jour une entité */
    void save(T entity);

    /** Met à jour une entité */
    void update(T entity);

    /** Supprime une entité */
    void delete(T entity);

    /** Supprime par ID */
    void deleteById(ID id);
}