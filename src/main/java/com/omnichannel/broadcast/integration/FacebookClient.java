
package com.omnichannel.broadcast.integration;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.concurrent.ThreadLocalRandom;

@ApplicationScoped
public class FacebookClient {

    private static final int MIN_DELAY_MS = 1000;
    private static final int MAX_DELAY_MS = 2000;
    private static final double FAILURE_RATE = 0.10;

    public void sendMessage(
            String recipientId,
            String message
    ) throws InterruptedException {

        validate(recipientId, message);

        int delay = ThreadLocalRandom.current()
                .nextInt(MIN_DELAY_MS, MAX_DELAY_MS + 1);

        Thread.sleep(delay);

        if (ThreadLocalRandom.current().nextDouble()
                < FAILURE_RATE) {

            throw new RuntimeException(
                "Facebook delivery failed for " + recipientId
            );
        }

        System.out.println(
            "[FACEBOOK] Message sent successfully to "
            + recipientId + " | Delay: " + delay + " ms"
        );
    }

    private void validate(
            String recipientId,
            String message
    ) {
        if (recipientId == null || recipientId.isBlank()) {
            throw new IllegalArgumentException(
                "Facebook recipient ID is required"
            );
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                "Facebook message cannot be empty"
            );
        }
    }
}
