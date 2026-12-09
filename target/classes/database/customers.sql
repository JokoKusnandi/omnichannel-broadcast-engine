
CREATE TABLE broadcast_db.customers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    name VARCHAR(150) NOT NULL,

    phone_number VARCHAR(20) NOT NULL UNIQUE,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_customer_status
        CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

INSERT INTO broadcast_db.customers (name, phone_number)
VALUES
('John Doe', '+628123456789'),
('Jane Smith', '+628123456780'),
('Michael Brown', '+628123456781'),
('Sarah Wilson', '+628123456782'),
('David Johnson', '+628123456783'),
('Emily Davis', '+628123456784'),
('Robert Miller', '+628123456785'),
('Jessica Garcia', '+628123456786'),
('Daniel Martinez', '+628123456787'),
('Olivia Anderson', '+628123456788');

CREATE INDEX idx_broadcast_status
ON broadcast_db.broadcasts(status);

CREATE INDEX idx_recipient_broadcast_status
ON broadcast_db.broadcast_recipients(broadcast_id, status);

CREATE INDEX idx_recipient_pending
ON broadcast_db.broadcast_recipients(broadcast_id, created_at)
WHERE status = 'PENDING';