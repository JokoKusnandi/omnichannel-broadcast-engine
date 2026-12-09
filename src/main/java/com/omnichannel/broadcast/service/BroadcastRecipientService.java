
package com.omnichannel.broadcast.service;

import com.omnichannel.broadcast.entity.BroadcastRecipient;
import com.omnichannel.broadcast.enums.MessageStatus;
import com.omnichannel.broadcast.repository.BroadcastRecipientRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class BroadcastRecipientService {

    @Inject
    private BroadcastRecipientRepository repository;

    public List<BroadcastRecipient> findPendingByBroadcastId(
            UUID broadcastId) {

        return repository.findPendingByBroadcastId(broadcastId);
    }

    public List<BroadcastRecipient> findByBroadcastId(
            UUID broadcastId) {

        return repository.findByBroadcastId(broadcastId);
    }


    /**
     * Get all recipients for a broadcast.
     */
    public List<BroadcastRecipient> getRecipients(UUID broadcastId) {

        if (broadcastId == null) {
            throw new IllegalArgumentException(
                "Broadcast ID is required"
            );
        }

        return repository.findByBroadcastId(broadcastId);
    }


    private BroadcastRecipient getRecipient(UUID recipientId) {

        return repository.findById(recipientId)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Recipient not found: " + recipientId
                )
            );
    }

    @Transactional
    public void markProcessing(UUID recipientId) {

        BroadcastRecipient recipient =
            getRecipient(recipientId);

        recipient.setStatus(MessageStatus.PROCESSING);
    }

    @Transactional
    public void markSent(UUID recipientId) {

        BroadcastRecipient recipient =
            getRecipient(recipientId);

        recipient.setStatus(MessageStatus.SENT);
        recipient.setSentAt(OffsetDateTime.now());
        recipient.setErrorMessage(null);
    }

    @Transactional
    public void markFailed(
            UUID recipientId,
            String errorMessage) {

        BroadcastRecipient recipient =
            getRecipient(recipientId);

        recipient.setStatus(MessageStatus.FAILED);
        recipient.setErrorMessage(errorMessage);
    }

    public long countByStatus(
            UUID broadcastId,
            MessageStatus status) {

        return repository.countByStatus(
            broadcastId,
            status
        );
    }
}
