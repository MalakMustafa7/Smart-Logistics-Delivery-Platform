ALTER TABLE shipments
    ADD COLUMN quote_id BINARY(16) NOT NULL,
    ADD CONSTRAINT uk_shipments_quote_id UNIQUE (quote_id);