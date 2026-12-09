
package com.omnichannel.broadcast.integration;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.concurrent.ThreadLocalRandom;

@ApplicationScoped
public class WhatsAppClient {

    private static final int MIN_DELAY_MS = 1000;
    private static final int MAX_DELAY_MS = 2000;
    private static final double FAILURE_RATE = 0.10;

    public void sendMessage(
            String phoneNumber,
            String message
    ) throws InterruptedException {

        validate(phoneNumber, message);

        int delay = ThreadLocalRandom.current()
                .nextInt(MIN_DELAY_MS, MAX_DELAY_MS + 1);

        Thread.sleep(delay);

        if (ThreadLocalRandom.current().nextDouble()
                < FAILURE_RATE) {

            throw new RuntimeException(
                "WhatsApp delivery failed for " + phoneNumber
            );
        }

        System.out.println(
            "[WHATSAPP] Message sent successfully to "
            + phoneNumber + " | Delay: " + delay + " ms"
        );
    }

    private void validate(
            String phoneNumber,
            String message
    ) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException(
                "WhatsApp phone number is required"
            );
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                "WhatsApp message cannot be empty"
            );
        }
    }
}
