CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_users_email (email),
    INDEX idx_users_role (role)
);

CREATE TABLE delivery_agents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    active_orders INT NOT NULL DEFAULT 0,
    completed_orders INT NOT NULL DEFAULT 0,
    rating DOUBLE NOT NULL DEFAULT 4.8,
    current_lat DOUBLE NOT NULL DEFAULT 12.9716,
    current_lng DOUBLE NOT NULL DEFAULT 77.5946,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_delivery_agents_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_agent_availability (available, active_orders),
    INDEX idx_agent_location (current_lat, current_lng)
);

CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(40) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    agent_id BIGINT,
    pickup_address VARCHAR(255) NOT NULL,
    pickup_lat DOUBLE NOT NULL,
    pickup_lng DOUBLE NOT NULL,
    drop_address VARCHAR(255) NOT NULL,
    drop_lat DOUBLE NOT NULL,
    drop_lng DOUBLE NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    item_count INT NOT NULL,
    status VARCHAR(30) NOT NULL,
    route_distance_km DOUBLE NOT NULL,
    predicted_eta_minutes INT NOT NULL,
    actual_delivery_minutes INT,
    explainability_reason VARCHAR(120) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    assigned_at TIMESTAMP NULL,
    delivered_at TIMESTAMP NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_orders_agent FOREIGN KEY (agent_id) REFERENCES delivery_agents(id),
    INDEX idx_orders_status_created (status, created_at),
    INDEX idx_orders_user_created (user_id, created_at),
    INDEX idx_orders_agent_status (agent_id, status)
);

CREATE TABLE prediction_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL UNIQUE,
    distance_km DOUBLE NOT NULL,
    active_orders_at_prediction BIGINT NOT NULL,
    predicted_minutes INT NOT NULL,
    actual_minutes INT,
    reason VARCHAR(120) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_predictions_order FOREIGN KEY (order_id) REFERENCES orders(id),
    INDEX idx_prediction_actual (actual_minutes)
);

CREATE TABLE order_status_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    old_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    changed_by BIGINT,
    note VARCHAR(255),
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_history_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_history_user FOREIGN KEY (changed_by) REFERENCES users(id),
    INDEX idx_history_order_time (order_id, changed_at)
);

CREATE TABLE riders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    phone VARCHAR(30) NOT NULL,
    vehicle_type VARCHAR(60),
    password VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL,
    INDEX idx_rider_status (status),
    INDEX idx_rider_email (email)
);
