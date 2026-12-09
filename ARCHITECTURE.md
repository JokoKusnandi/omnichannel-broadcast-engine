# Architecture Decision – Omnichannel Broadcast Engine

## 1. Architecture: Asynchronous Processing Model

I chose Jakarta ManagedExecutorService to execute broadcast operations asynchronously.

The main reason is to prevent blocking the JSF request thread while external messaging APIs are being processed.

When a user starts a broadcast, the application creates a broadcast record and its recipient records in PostgreSQL. The application then submits a background task to the managed executor.

Each recipient is processed independently, and its delivery status is persisted in the database.

I use database-backed progress tracking combined with PrimeFaces AJAX polling. This approach prevents background threads from directly modifying JSF ViewScoped state and avoids potential thread-safety issues.

For the current prototype, this architecture is simple and sufficient while maintaining a clear separation between presentation, business logic, and integration layers.

## 2. Scalability: Handling 50,000 Recipients

For 50,000 recipients, I would evolve the current implementation into a distributed asynchronous processing architecture.

The main improvements would include:

- Introducing RabbitMQ or Apache Kafka as a message broker.
- Processing recipients in configurable batches.
- Using multiple bounded background workers.
- Implementing database connection pooling and optimized indexes.
- Applying rate limiting to control external API throughput.
- Implementing retry mechanisms with exponential backoff.
- Using database pagination instead of loading all recipients into memory.
- Monitoring processing throughput, failures, and queue depth.

I would also consider the Transactional Outbox Pattern to ensure that broadcast tasks are not lost between database persistence and message publication.

## 3. Resilience: Handling Rate Limit Errors

When an external API returns HTTP 429 Too Many Requests, the system should not immediately mark the message as permanently failed.

Instead, I would implement:

- Exponential backoff with jitter.
- Respecting the Retry-After response header.
- Persistent message status and retry counters.
- Configurable maximum retry attempts.
- Dead Letter Queue handling for messages that exceed retry limits.
- Idempotency keys to prevent duplicate message delivery when supported by the provider.

These mechanisms help ensure that temporary external API failures do not result in permanent message loss.

The overall objective is to build a reliable messaging workflow that can recover from temporary failures while maintaining delivery status visibility.