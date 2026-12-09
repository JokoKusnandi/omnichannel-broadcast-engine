CREATE TABLE broadcast_db.broadcast_recipients (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    broadcast_id UUID NOT NULL,
    customer_id UUID NOT NULL,

    phone_number VARCHAR(20) NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

    retry_count INTEGER NOT NULL DEFAULT 0,

    error_message TEXT,

    sent_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_recipient_broadcast
        FOREIGN KEY (broadcast_id)
        REFERENCES broadcast_db.broadcasts(id),

    CONSTRAINT fk_recipient_customer
        FOREIGN KEY (customer_id)
        REFERENCES broadcast_db.customers(id),

    CONSTRAINT uq_broadcast_customer
        UNIQUE (broadcast_id, customer_id),

    CONSTRAINT chk_recipient_status
        CHECK (
            status IN (
                'PENDING',
                'PROCESSING',
                'SENT',
                'FAILED'
            )
        )
);