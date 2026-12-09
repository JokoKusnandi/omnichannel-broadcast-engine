
package com.omnichannel.broadcast.service;

import com.omnichannel.broadcast.entity.Broadcast;
import com.omnichannel.broadcast.entity.BroadcastRecipient;
import com.omnichannel.broadcast.entity.Customer;
import com.omnichannel.broadcast.enums.BroadcastStatus;
import com.omnichannel.broadcast.enums.ChannelType;
import com.omnichannel.broadcast.enums.MessageStatus;
import com.omnichannel.broadcast.repository.BroadcastRepository;
import com.omnichannel.broadcast.repository.BroadcastRecipientRepository;
import com.omnichannel.broadcast.repository.CustomerRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class BroadcastService {

    @Inject
    private BroadcastRepository broadcastRepository;

    @Inject
    private BroadcastRecipientRepository recipientRepository;

    @Inject
    private CustomerRepository customerRepository;

    /**
     * Create a new broadcast and generate recipients.
     */
    @Transactional
    public Broadcast createBroadcast(
            String name,
            String message,
            ChannelType channel) {

        validateBroadcast(name, message, channel);

        // Get all active customers
        List<Customer> customers =
            customerRepository.findActiveCustomers();

        if (customers.isEmpty()) {
            throw new IllegalStateException(
                "No active customers available"
            );
        }

        // Create broadcast
        Broadcast broadcast = new Broadcast();

        broadcast.setName(name.trim());
        broadcast.setMessage(message.trim());
        broadcast.setChannel(channel);
        broadcast.setStatus(BroadcastStatus.QUEUED);

        broadcast.setTotalRecipients(customers.size());
        broadcast.setSentCount(0);
        broadcast.setFailedCount(0);

        // Save broadcast first
        broadcastRepository.save(broadcast);

        // Generate broadcast recipients
        for (Customer customer : customers) {

            BroadcastRecipient recipient =
                new BroadcastRecipient();

            recipient.setBroadcast(broadcast);
            recipient.setCustomer(customer);
            recipient.setStatus(MessageStatus.PENDING);

            // Maintain bidirectional relationship
            broadcast.addRecipient(recipient);

            recipientRepository.save(recipient);
        }

        return broadcast;
    }

    /**
     * Get all broadcasts.
     */
    public List<Broadcast> getAllBroadcasts() {
        return broadcastRepository.findAll();
    }

    /**
     * Get broadcast by ID.
     */
    public Optional<Broadcast> getBroadcastById(UUID id) {
        return broadcastRepository.findById(id);
    }

    /**
     * Get latest broadcasts.
     */
    public List<Broadcast> getLatestBroadcasts(int limit) {

        if (limit <= 0) {
            throw new IllegalArgumentException(
                "Limit must be greater than zero"
            );
        }

        return broadcastRepository.findLatest(limit);
    }

    /**
     * Get broadcasts by status.
     */
    public List<Broadcast> getBroadcastsByStatus(
            BroadcastStatus status) {

        return broadcastRepository.findByStatus(status);
    }

    /**
     * Delete a broadcast.
     */
    @Transactional
    public void deleteBroadcast(UUID id) {

       broadcastRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Broadcast not found: " + id
            ));

         broadcastRepository.delete(id);
    }


    /**
     * Change broadcast status from QUEUED to PROCESSING.
     */
    @Transactional
    public void markBroadcastProcessing(UUID broadcastId) {

        Broadcast broadcast = broadcastRepository.findById(broadcastId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Broadcast not found: " + broadcastId
            ));

        // Prevent starting a broadcast that is not queued.
        if (broadcast.getStatus() != BroadcastStatus.QUEUED) {
            throw new IllegalStateException(
                "Broadcast cannot be started. Current status: "
                + broadcast.getStatus()
            );
        }

        broadcast.setStatus(BroadcastStatus.PROCESSING);
    }


    
    /**
     * Update sent and failed counters based on recipient statuses.
     */
    @Transactional
    public void updateProgress(UUID broadcastId) {

        Broadcast broadcast = broadcastRepository.findById(broadcastId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Broadcast not found: " + broadcastId
            ));

        long sent = recipientRepository.countByStatus(
            broadcastId,
            MessageStatus.SENT
        );

        long failed = recipientRepository.countByStatus(
            broadcastId,
            MessageStatus.FAILED
        );

        broadcast.setSentCount(Math.toIntExact(sent));
        broadcast.setFailedCount(Math.toIntExact(failed));
    }

    /**
     * Complete broadcast only when no recipients remain pending
     * or processing.
     */
    @Transactional
    public void completeBroadcast(UUID broadcastId) {

        Broadcast broadcast = broadcastRepository.findById(broadcastId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Broadcast not found: " + broadcastId
            ));

        long pending = recipientRepository.countByStatus(
            broadcastId,
            MessageStatus.PENDING
        );

        long processing = recipientRepository.countByStatus(
            broadcastId,
            MessageStatus.PROCESSING
        );

        // Do not complete while recipients are unfinished.
        if (pending > 0 || processing > 0) {
            return;
        }

        long sent = recipientRepository.countByStatus(
            broadcastId,
            MessageStatus.SENT
        );

        long failed = recipientRepository.countByStatus(
            broadcastId,
            MessageStatus.FAILED
        );

        broadcast.setSentCount(Math.toIntExact(sent));
        broadcast.setFailedCount(Math.toIntExact(failed));

        if (sent > 0 && failed > 0) {
            broadcast.setStatus(BroadcastStatus.COMPLETED_WITH_ERRORS);
        } else if (failed > 0) {
            broadcast.setStatus(BroadcastStatus.FAILED);
        } else {
            broadcast.setStatus(BroadcastStatus.COMPLETED);
        }
    }

    /**
     * Mark broadcast as failed when an unexpected worker error occurs.
     */
    @Transactional
    public void markBroadcastFailed(UUID broadcastId, String errorMessage) {

        Broadcast broadcast = broadcastRepository.findById(broadcastId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Broadcast not found: " + broadcastId
            ));

        broadcast.setStatus(BroadcastStatus.FAILED);

        System.err.println(
            "[BROADCAST] Failed: " + broadcastId
            + " - " + errorMessage
        );
    }


    /**
     * Validate broadcast input.
     */
    private void validateBroadcast(
            String name,
            String message,
            ChannelType channel) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                "Broadcast name is required"
            );
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                "Broadcast message is required"
            );
        }

        if (channel == null) {
            throw new IllegalArgumentException(
                "Broadcast channel is required"
            );
        }
    }
}

