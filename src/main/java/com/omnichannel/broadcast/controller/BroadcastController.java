
package com.omnichannel.broadcast.controller;

import com.omnichannel.broadcast.entity.Broadcast;
import com.omnichannel.broadcast.entity.BroadcastRecipient;
import com.omnichannel.broadcast.entity.Customer;
import com.omnichannel.broadcast.enums.ChannelType;
import com.omnichannel.broadcast.enums.MessageStatus;
import com.omnichannel.broadcast.service.BroadcastProcessingService;
import com.omnichannel.broadcast.service.BroadcastRecipientService;
import com.omnichannel.broadcast.service.BroadcastService;
import com.omnichannel.broadcast.service.CustomerService;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("broadcastController")
@ViewScoped
public class BroadcastController implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final Logger LOGGER =
        Logger.getLogger(BroadcastController.class.getName());

    @Inject
    private CustomerService customerService;

    @Inject
    private BroadcastService broadcastService;

    @Inject
    private BroadcastRecipientService recipientService;

    @Inject
    private BroadcastProcessingService broadcastProcessingService;

    // Form fields
    private String broadcastName;
    private String message;
    private ChannelType selectedChannel = ChannelType.WHATSAPP;

    // Page data
    private List<Customer> customers = new ArrayList<>();
    private List<Broadcast> broadcasts = new ArrayList<>();
    private List<BroadcastRecipient> recipients = new ArrayList<>();

    private UUID selectedBroadcastId;

    @PostConstruct
    public void init() {
        loadCustomers();
        loadBroadcasts();
    }

    public void loadCustomers() {
        customers = customerService.getActiveCustomers();
    }

    public void loadBroadcasts() {
        broadcasts = broadcastService.getLatestBroadcasts(20);
    }

    /**
     * Create a new broadcast.
     */
    public void createBroadcast() {

        try {

            Broadcast broadcast =
                broadcastService.createBroadcast(
                    broadcastName,
                    message,
                    selectedChannel
                );

            addMessage(
                FacesMessage.SEVERITY_INFO,
                "Success",
                "Broadcast created successfully. "
                    + "Total recipients: "
                    + broadcast.getTotalRecipients()
            );

            // Reset form
            broadcastName = null;
            message = null;
            selectedChannel = ChannelType.WHATSAPP;

            // Refresh broadcast list
            loadBroadcasts();

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            addMessage(
                FacesMessage.SEVERITY_WARN,
                "Validation Error",
                e.getMessage()
            );

        } catch (Exception e) {

            LOGGER.log(
                Level.SEVERE,
                "Failed to create broadcast",
                e
            );

            addMessage(
                FacesMessage.SEVERITY_ERROR,
                "Error",
                "Unable to create broadcast. Please try again."
            );
        }
    }


    /**
     * Start asynchronous broadcast processing.
     */
    public void startBroadcast(UUID broadcastId) {

        try {

            if (broadcastId == null) {
                throw new IllegalArgumentException(
                    "Broadcast ID is required"
                );
            }

            // Submit broadcast to ManagedExecutorService.
            broadcastProcessingService.startBroadcast(broadcastId);

            addMessage(
                FacesMessage.SEVERITY_INFO,
                "Broadcast Started",
                "Broadcast has been submitted for asynchronous processing."
            );

            // Refresh broadcast list.
            loadBroadcasts();

            // Load recipients for the selected broadcast.
            selectedBroadcastId = broadcastId;
            recipients = recipientService.findByBroadcastId(
                broadcastId
            );

        } catch (IllegalArgumentException |
                IllegalStateException e) {

            addMessage(
                FacesMessage.SEVERITY_WARN,
                "Unable to Start Broadcast",
                e.getMessage()
            );

        } catch (Exception e) {

            LOGGER.log(
                Level.SEVERE,
                "Failed to start broadcast: " + broadcastId,
                e
            );

            addMessage(
                FacesMessage.SEVERITY_ERROR,
                "Error",
                "Unable to start broadcast processing."
            );
        }
    }


    /**
     * View recipients of a broadcast.
     */
    public void viewRecipients(UUID broadcastId) {

        try {

            if (broadcastId == null) {
                throw new IllegalArgumentException(
                    "Broadcast ID is required"
                );
            }

            selectedBroadcastId = broadcastId;

            recipients = recipientService.getRecipients(
                broadcastId
            );

        } catch (Exception e) {

            LOGGER.log(
                Level.SEVERE,
                "Failed to load broadcast recipients",
                e
            );

            addMessage(
                FacesMessage.SEVERITY_ERROR,
                "Error",
                "Unable to load recipients."
            );
        }
    }

    /**
     * Refresh page data.
     */
    public void refresh() {
        loadCustomers();
        loadBroadcasts();

        if (selectedBroadcastId != null) {
            recipients = recipientService.getRecipients(
                selectedBroadcastId
            );
        }
    }

    /**
     * Add JSF notification.
     */
    private void addMessage(
            FacesMessage.Severity severity,
            String summary,
            String detail) {

        FacesContext.getCurrentInstance().addMessage(
            null,
            new FacesMessage(severity, summary, detail)
        );
    }

    // Available channels

    public ChannelType[] getAvailableChannels() {
        return ChannelType.values();
    }

    // Recipient status helpers

    public long getPendingCount() {
        return countByStatus(MessageStatus.PENDING);
    }

    public long getSentCount() {
        return countByStatus(MessageStatus.SENT);
    }

    public long getFailedCount() {
        return countByStatus(MessageStatus.FAILED);
    }

    private long countByStatus(MessageStatus status) {

        if (recipients == null) {
            return 0;
        }

        return recipients.stream()
            .filter(r -> r.getStatus() == status)
            .count();
    }

    // Getters and setters

    public String getBroadcastName() {
        return broadcastName;
    }

    public void setBroadcastName(String broadcastName) {
        this.broadcastName = broadcastName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public ChannelType getSelectedChannel() {
        return selectedChannel;
    }

    public void setSelectedChannel(ChannelType selectedChannel) {
        this.selectedChannel = selectedChannel;
    }

    public List<Customer> getCustomers() {
        return customers;
    }

    public List<Broadcast> getBroadcasts() {
        return broadcasts;
    }

    public List<BroadcastRecipient> getRecipients() {
        return recipients;
    }

    public UUID getSelectedBroadcastId() {
        return selectedBroadcastId;
    }

    public void setSelectedBroadcastId(UUID selectedBroadcastId) {
        this.selectedBroadcastId = selectedBroadcastId;
    }

    public int getProgressPercentage() {

        if (recipients == null || recipients.isEmpty()) {
            return 0;
        }

        long processed = recipients.stream()
            .filter(r ->
                r.getStatus() == MessageStatus.SENT ||
                r.getStatus() == MessageStatus.FAILED
            )
            .count();

        return (int) ((processed * 100) / recipients.size());
    }
}

