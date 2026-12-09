
package com.omnichannel.broadcast.repository;

import com.omnichannel.broadcast.entity.Broadcast;
import com.omnichannel.broadcast.enums.BroadcastStatus;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class BroadcastRepository {

    @PersistenceContext(unitName = "broadcastPU")
    private EntityManager entityManager;

    public Broadcast save(Broadcast broadcast) {
        entityManager.persist(broadcast);
        return broadcast;
    }

    public Optional<Broadcast> findById(UUID id) {
        return Optional.ofNullable(
            entityManager.find(Broadcast.class, id)
        );
    }

    public List<Broadcast> findAll() {
        return entityManager.createQuery(
            "SELECT b FROM Broadcast b ORDER BY b.createdAt DESC",
            Broadcast.class
        ).getResultList();
    }

    public List<Broadcast> findByStatus(
            BroadcastStatus status) {

        return entityManager.createQuery(
            "SELECT b FROM Broadcast b " +
            "WHERE b.status = :status " +
            "ORDER BY b.createdAt DESC",
            Broadcast.class
        )
        .setParameter("status", status)
        .getResultList();
    }

    public List<Broadcast> findLatest(int limit) {
        return entityManager.createQuery(
            "SELECT b FROM Broadcast b ORDER BY b.createdAt DESC",
            Broadcast.class
        )
        .setMaxResults(limit)
        .getResultList();
    }

    public void delete(UUID id) {
        findById(id).ifPresent(entityManager::remove);
    }
}
