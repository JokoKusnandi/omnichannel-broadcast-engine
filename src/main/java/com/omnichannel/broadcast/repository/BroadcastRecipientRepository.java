
package com.omnichannel.broadcast.repository;

import com.omnichannel.broadcast.entity.BroadcastRecipient;
import com.omnichannel.broadcast.enums.MessageStatus;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class BroadcastRecipientRepository {

    @PersistenceContext(unitName = "broadcastPU")
    private EntityManager entityManager;

    public BroadcastRecipient save(
            BroadcastRecipient recipient) {

        entityManager.persist(recipient);
        return recipient;
    }

    public Optional<BroadcastRecipient> findById(UUID id) {
        return Optional.ofNullable(
            entityManager.find(BroadcastRecipient.class, id)
        );
    }

    public List<BroadcastRecipient> findByBroadcastId(
            UUID broadcastId) {

        return entityManager.createQuery(
            "SELECT r FROM BroadcastRecipient r " +
            "JOIN FETCH r.customer " +
            "WHERE r.broadcast.id = :broadcastId " +
            "ORDER BY r.createdAt ASC",
            BroadcastRecipient.class
        )
        .setParameter("broadcastId", broadcastId)
        .getResultList();
    }

    public List<BroadcastRecipient> findByStatus(
            UUID broadcastId,
            MessageStatus status) {

        return entityManager.createQuery(
            "SELECT r FROM BroadcastRecipient r " +
            "JOIN FETCH r.customer " +
            "WHERE r.broadcast.id = :broadcastId " +
            "AND r.status = :status " +
            "ORDER BY r.createdAt ASC",
            BroadcastRecipient.class
        )
        .setParameter("broadcastId", broadcastId)
        .setParameter("status", status)
        .getResultList();
    }

    public List<BroadcastRecipient> findPendingRecipients(
            UUID broadcastId,
            int limit) {

        return entityManager.createQuery(
            "SELECT r FROM BroadcastRecipient r " +
            "JOIN FETCH r.customer " +
            "WHERE r.broadcast.id = :broadcastId " +
            "AND r.status = :status " +
            "ORDER BY r.createdAt ASC",
            BroadcastRecipient.class
        )
        .setParameter("broadcastId", broadcastId)
        .setParameter("status", MessageStatus.PENDING)
        .setMaxResults(limit)
        .getResultList();
    }


// public List<BroadcastRecipient> findPendingByBroadcastId(
//         UUID broadcastId
// ) {
//     return entityManager.createQuery(
//         "SELECT r FROM BroadcastRecipient r " +
//         "JOIN FETCH r.customer " +
//         "WHERE r.broadcast.id = :broadcastId " +
//         "AND r.status = :status " +
//         "ORDER BY r.createdAt ASC",
//         BroadcastRecipient.class
//     )
//     .setParameter("broadcastId", broadcastId)
//     .setParameter("status", MessageStatus.PENDING)
//     .getResultList();
// }

    public List<BroadcastRecipient> findPendingByBroadcastId(
            UUID broadcastId) {

        return findByStatus(
            broadcastId,
            MessageStatus.PENDING
        );
    }


    public long countByStatus(
            UUID broadcastId,
            MessageStatus status) {

        return entityManager.createQuery(
            "SELECT COUNT(r) FROM BroadcastRecipient r " +
            "WHERE r.broadcast.id = :broadcastId " +
            "AND r.status = :status",
            Long.class
        )
        .setParameter("broadcastId", broadcastId)
        .setParameter("status", status)
        .getSingleResult();
    }


public long countByBroadcastIdAndStatus(
        UUID broadcastId,
        MessageStatus status
) {
    return entityManager.createQuery(
        "SELECT COUNT(r) FROM BroadcastRecipient r " +
        "WHERE r.broadcast.id = :broadcastId " +
        "AND r.status = :status",
        Long.class
    )
    .setParameter("broadcastId", broadcastId)
    .setParameter("status", status)
    .getSingleResult();
}

}
