
package com.omnichannel.broadcast.worker;

import com.omnichannel.broadcast.entity.Broadcast;
import com.omnichannel.broadcast.entity.BroadcastRecipient;
import com.omnichannel.broadcast.enums.ChannelType;
import com.omnichannel.broadcast.integration.FacebookClient;
// import com.omnichannel.broadcast.integration.MockMessagingGateway;
import com.omnichannel.broadcast.integration.WhatsAppClient;
import com.omnichannel.broadcast.service.BroadcastRecipientService;
import com.omnichannel.broadcast.service.BroadcastService;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class BroadcastWorker {

    @Inject
    private BroadcastService broadcastService;

    @Inject
    private BroadcastRecipientService recipientService;

    // @Inject
    // private MockMessagingGateway messagingGateway;

    @Inject
    private WhatsAppClient whatsAppClient;

    @Inject
    private FacebookClient facebookClient;


    private void sendMessage(
            ChannelType channel,
            String recipient,
            String message
    ) throws InterruptedException {

        switch (channel) {

            case WHATSAPP:
                whatsAppClient.sendMessage(recipient, message);
                break;

            case FACEBOOK:
                facebookClient.sendMessage(recipient, message);
                break;

            default:
                throw new IllegalArgumentException(
                    "Unsupported channel: " + channel
                );
        }
    }


    public void processBroadcast(UUID broadcastId) {

        System.out.println(
            "[WORKER] Starting broadcast: " + broadcastId
        );

        try {
            Broadcast broadcast = broadcastService
                                .getBroadcastById(broadcastId)
                                .orElseThrow(() -> new IllegalArgumentException(
                                    "Broadcast not found: " + broadcastId
                                ));

            if (broadcast == null) {
                throw new IllegalArgumentException(
                    "Broadcast not found: " + broadcastId
                );
            }

            List<BroadcastRecipient> recipients = 
                    recipientService.findPendingByBroadcastId(
                        broadcastId
                    );

            for (BroadcastRecipient recipient : recipients) {

                UUID recipientId = recipient.getId();

                try {
                    recipientService.markProcessing(recipientId);

                    // messagingGateway.send(
                    //     broadcast.getChannel(),
                    //     recipient.getCustomer().getPhoneNumber(),
                    //     broadcast.getMessage()
                    // );
                    sendMessage(
                    broadcast.getChannel(),
                    recipient.getCustomer().getPhoneNumber(),
                    broadcast.getMessage()
                    );

                    recipientService.markSent(recipientId);

                    System.out.println(
                        "[WORKER] Recipient SENT: " + recipientId
                    );

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    recipientService.markFailed(
                        recipientId,
                        "Processing interrupted"
                    );

                    System.err.println(
                        "[WORKER] Interrupted: " + recipientId
                    );

                    break;

                } catch (Exception e) {

                    recipientService.markFailed(
                        recipientId,
                        e.getMessage()
                    );

                    System.err.println(
                        "[WORKER] Recipient FAILED: "
                        + recipientId + " - " + e.getMessage()
                    );
                }

                // Update progress after each recipient
                broadcastService.updateProgress(broadcastId);
            }

            broadcastService.completeBroadcast(broadcastId);

            System.out.println(
                "[WORKER] Broadcast completed: " + broadcastId
            );

        } catch (Exception e) {

            broadcastService.markBroadcastFailed(
                broadcastId,
                e.getMessage()
            );

            System.err.println(
                "[WORKER] Broadcast failed: " + e.getMessage()
            );
        }
    }
}

