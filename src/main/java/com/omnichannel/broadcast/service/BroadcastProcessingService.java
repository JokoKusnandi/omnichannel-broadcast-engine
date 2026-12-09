
package com.omnichannel.broadcast.service;

import com.omnichannel.broadcast.worker.BroadcastWorker;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.annotation.Resource;
import jakarta.enterprise.concurrent.ManagedExecutorService;

import java.util.UUID;
import java.util.concurrent.RejectedExecutionException;

@ApplicationScoped
public class BroadcastProcessingService {

    @Inject
    private BroadcastWorker broadcastWorker;

    @Inject
    private BroadcastService broadcastService;

    @Resource(lookup = "java:comp/DefaultManagedExecutorService")
    private ManagedExecutorService executor;

    public void startBroadcast(UUID broadcastId) {

        if (broadcastId == null) {
            throw new IllegalArgumentException(
                "Broadcast ID is required"
            );
        }

        // Persist PROCESSING status before submitting background task
        broadcastService.markBroadcastProcessing(broadcastId);

        try {
            executor.submit(() ->
                broadcastWorker.processBroadcast(broadcastId)
            );

            System.out.println(
                "[ASYNC] Broadcast submitted: " + broadcastId
            );

        } catch (RejectedExecutionException e) {

            broadcastService.markBroadcastFailed(
                broadcastId,
                "Unable to submit background task: " + e.getMessage()
            );

            throw new IllegalStateException(
                "Unable to start broadcast processing", e
            );
        }
    }
}
