CREATE TABLE shipment_status_history (
    id BIGINT NOT NULL AUTO_INCREMENT,

    shipment_id BIGINT NOT NULL,

    previous_status VARCHAR(30) NULL,
    new_status VARCHAR(30) NOT NULL,

    actor_type VARCHAR(30) NOT NULL,
    actor_id BIGINT NULL,

    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_shipment_status_history
        PRIMARY KEY (id),

    CONSTRAINT fk_shipment_status_history_shipment
        FOREIGN KEY (shipment_id)
        REFERENCES shipments(id)
);

ALTER TABLE shipments
ADD COLUMN currency VARCHAR(3) NOT NULL DEFAULT 'EGP';

ALTER TABLE delivery_agents
ADD COLUMN approval_status VARCHAR(20) NOT NULL DEFAULT 'PENDING';