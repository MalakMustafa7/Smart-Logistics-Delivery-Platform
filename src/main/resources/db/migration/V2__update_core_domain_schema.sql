ALTER TABLE users
ADD COLUMN role VARCHAR(50) NULL;

UPDATE users u
JOIN roles r ON r.id = u.role_id
SET u.role = UPPER(r.name);

ALTER TABLE users
MODIFY COLUMN role VARCHAR(50) NOT NULL;

ALTER TABLE users
DROP FOREIGN KEY fk_users_role;

ALTER TABLE users
DROP COLUMN role_id;



DROP TABLE role_permissions;
DROP TABLE permissions;
DROP TABLE roles;


DROP TABLE shipments;
DROP TABLE addresses;
DROP TABLE delivery_agents;



CREATE TABLE delivery_agents (

    id BIGINT NOT NULL AUTO_INCREMENT,

    user_id BIGINT NOT NULL,

    status VARCHAR(30) NOT NULL,

    current_latitude DOUBLE NULL,

    current_longitude DOUBLE NULL,

    last_location_updated_at TIMESTAMP(6) NULL,

    CONSTRAINT pk_delivery_agents
        PRIMARY KEY (id),

    CONSTRAINT uk_delivery_agents_user
        UNIQUE (user_id),

    CONSTRAINT fk_delivery_agents_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)

);



CREATE TABLE shipments (

    id BIGINT NOT NULL AUTO_INCREMENT,

    customer_id BIGINT NOT NULL,

    delivery_agent_id BIGINT NULL,

    -- Pickup Address Snapshot

    pickup_governorate VARCHAR(100) NOT NULL,

    pickup_city VARCHAR(100) NOT NULL,

    pickup_street VARCHAR(255) NOT NULL,

    pickup_latitude DOUBLE NOT NULL,

    pickup_longitude DOUBLE NOT NULL,

    -- Delivery Address Snapshot

    delivery_governorate VARCHAR(100) NOT NULL,

    delivery_city VARCHAR(100) NOT NULL,

    delivery_street VARCHAR(255) NOT NULL,

    delivery_latitude DOUBLE NOT NULL,

    delivery_longitude DOUBLE NOT NULL,

    -- Shipment Information

    description VARCHAR(255) NOT NULL,

    weight DECIMAL(8,3) NOT NULL,

    status VARCHAR(30) NOT NULL,

    -- Pricing Snapshot

    distance_km DECIMAL(8,3) NOT NULL,

    price DECIMAL(10,2) NOT NULL,

    rate_per_km_used DECIMAL(8,2) NOT NULL,

    CONSTRAINT pk_shipments
        PRIMARY KEY (id),

    CONSTRAINT fk_shipments_customer
        FOREIGN KEY (customer_id)
        REFERENCES users(id),

    CONSTRAINT fk_shipments_delivery_agent
        FOREIGN KEY (delivery_agent_id)
        REFERENCES delivery_agents(id)

);

