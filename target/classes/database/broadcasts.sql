CREATE TABLE broadcast_db.broadcasts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    name VARCHAR(150),

    channel VARCHAR(30) NOT NULL,

    message TEXT NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'QUEUED',

    total_recipients INTEGER NOT NULL DEFAULT 0,

    sent_count INTEGER NOT NULL DEFAULT 0,

    failed_count INTEGER NOT NULL DEFAULT 0,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    started_at TIMESTAMPTZ,

    completed_at TIMESTAMPTZ,

    CONSTRAINT chk_broadcast_channel
        CHECK (channel IN ('WHATSAPP', 'FACEBOOK')),

    CONSTRAINT chk_broadcast_status
        CHECK (status IN (
            'QUEUED',
            'PROCESSING',
            'COMPLETED',
            'COMPLETED_WITH_ERRORS',
            'FAILED'
        ))
);