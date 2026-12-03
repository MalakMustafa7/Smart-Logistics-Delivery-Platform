CREATE TABLE roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,

    CONSTRAINT pk_roles PRIMARY KEY (id),
    CONSTRAINT uk_roles_name UNIQUE (name)
);

CREATE TABLE permissions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,

    CONSTRAINT pk_permissions PRIMARY KEY (id),
    CONSTRAINT uk_permissions_name UNIQUE (name)
);


CREATE TABLE role_permissions (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,

    CONSTRAINT pk_role_permissions
        PRIMARY KEY (role_id, permission_id),

    CONSTRAINT fk_role_permissions_role
        FOREIGN KEY (role_id) REFERENCES roles(id),

    CONSTRAINT fk_role_permissions_permission
        FOREIGN KEY (permission_id) REFERENCES permissions(id)
);


CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255),
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    role_id BIGINT NOT NULL,

    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),

    CONSTRAINT fk_users_role
        FOREIGN KEY (role_id) REFERENCES roles(id)
);



CREATE TABLE delivery_agents (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    status VARCHAR(255) NOT NULL,

    CONSTRAINT pk_delivery_agents PRIMARY KEY (id),
    CONSTRAINT uk_delivery_agents_user UNIQUE (user_id),

    CONSTRAINT fk_delivery_agents_user
        FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE addresses (
    id BIGINT NOT NULL AUTO_INCREMENT,
    city VARCHAR(255),
    street VARCHAR(255),
    governorate VARCHAR(255),

    CONSTRAINT pk_addresses PRIMARY KEY (id)
);


CREATE TABLE shipments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    customer_id BIGINT NOT NULL,
    delivery_agent_id BIGINT NOT NULL,
    pickup_add_id BIGINT NOT NULL,
    delivery_add_id BIGINT NOT NULL,
    description VARCHAR(255) NOT NULL,
    weight DECIMAL(8,3) NOT NULL,
    status VARCHAR(255) NOT NULL,

    CONSTRAINT pk_shipments PRIMARY KEY (id),

    CONSTRAINT uk_shipments_pickup_address
        UNIQUE (pickup_add_id),

    CONSTRAINT uk_shipments_delivery_address
        UNIQUE (delivery_add_id),

    CONSTRAINT fk_shipments_customer
        FOREIGN KEY (customer_id) REFERENCES users(id),

    CONSTRAINT fk_shipments_delivery_agent
        FOREIGN KEY (delivery_agent_id) REFERENCES delivery_agents(id),

    CONSTRAINT fk_shipments_pickup_address
        FOREIGN KEY (pickup_add_id) REFERENCES addresses(id),

    CONSTRAINT fk_shipments_delivery_address
        FOREIGN KEY (delivery_add_id) REFERENCES addresses(id)
);


CREATE TABLE user_session (
    id BINARY(16) NOT NULL,
    current_access_token_version BIGINT NOT NULL DEFAULT 0,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP(6),
    expired_at TIMESTAMP(6),
    user_id BIGINT NOT NULL,

    CONSTRAINT pk_user_session PRIMARY KEY (id),

    CONSTRAINT fk_user_session_user
        FOREIGN KEY (user_id) REFERENCES users(id)
);


CREATE TABLE refresh_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    token_hash VARCHAR(255) NOT NULL,
    user_id BIGINT NOT NULL,
    family_id BINARY(16) NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    expires_at TIMESTAMP(6),
    created_at TIMESTAMP(6),

    CONSTRAINT pk_refresh_tokens PRIMARY KEY (id),
    CONSTRAINT uk_refresh_tokens_token_hash UNIQUE (token_hash),

    CONSTRAINT fk_refresh_tokens_user
        FOREIGN KEY (user_id) REFERENCES users(id),

    CONSTRAINT fk_refresh_tokens_session
        FOREIGN KEY (family_id) REFERENCES user_session(id)
);
