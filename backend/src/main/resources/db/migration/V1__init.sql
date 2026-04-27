CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    name VARCHAR(40) NOT NULL UNIQUE
);

CREATE TABLE app_users (
    id BIGSERIAL PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    email VARCHAR(160) NOT NULL UNIQUE,
    full_name VARCHAR(160) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    role_id BIGINT NOT NULL REFERENCES roles(id)
);

CREATE TABLE refresh_tokens (
    id BIGSERIAL PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    token VARCHAR(120) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    user_id BIGINT NOT NULL REFERENCES app_users(id)
);

CREATE TABLE drivers (
    id BIGSERIAL PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    full_name VARCHAR(160) NOT NULL,
    license_number VARCHAR(80) NOT NULL UNIQUE,
    phone VARCHAR(40),
    status VARCHAR(40) NOT NULL
);

CREATE TABLE vehicles (
    id BIGSERIAL PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    plate_number VARCHAR(40) NOT NULL UNIQUE,
    vin VARCHAR(40) NOT NULL UNIQUE,
    model VARCHAR(120) NOT NULL,
    manufacture_year INTEGER,
    fuel_type VARCHAR(40) NOT NULL,
    tank_capacity_liters NUMERIC(10,2) NOT NULL,
    average_consumption_per100km NUMERIC(10,2) NOT NULL,
    odometer_km NUMERIC(12,2) NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL,
    assigned_driver_id BIGINT REFERENCES drivers(id)
);

CREATE TABLE telematics_devices (
    id BIGSERIAL PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    imei VARCHAR(80) NOT NULL UNIQUE,
    provider VARCHAR(120) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    installed_at TIMESTAMPTZ,
    vehicle_id BIGINT NOT NULL UNIQUE REFERENCES vehicles(id)
);

CREATE TABLE telemetry_records (
    id BIGSERIAL PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    vehicle_id BIGINT NOT NULL REFERENCES vehicles(id),
    recorded_at TIMESTAMPTZ NOT NULL,
    latitude NUMERIC(10,6) NOT NULL,
    longitude NUMERIC(10,6) NOT NULL,
    speed_kmh NUMERIC(8,2) NOT NULL,
    odometer_km NUMERIC(12,2) NOT NULL,
    fuel_level_liters NUMERIC(10,2) NOT NULL,
    engine_on BOOLEAN NOT NULL DEFAULT TRUE,
    external_temp_c NUMERIC(6,2)
);

CREATE TABLE fuel_cards (
    id BIGSERIAL PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    card_number VARCHAR(80) NOT NULL UNIQUE,
    provider VARCHAR(120) NOT NULL,
    limit_per_month NUMERIC(12,2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    vehicle_id BIGINT REFERENCES vehicles(id)
);

CREATE TABLE fuel_transactions (
    id BIGSERIAL PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    vehicle_id BIGINT NOT NULL REFERENCES vehicles(id),
    driver_id BIGINT REFERENCES drivers(id),
    fuel_card_id BIGINT REFERENCES fuel_cards(id),
    transaction_time TIMESTAMPTZ NOT NULL,
    liters NUMERIC(10,2) NOT NULL,
    amount NUMERIC(12,2) NOT NULL,
    station_name VARCHAR(160),
    odometer_km NUMERIC(12,2) NOT NULL
);

CREATE TABLE route_assignments (
    id BIGSERIAL PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    vehicle_id BIGINT NOT NULL REFERENCES vehicles(id),
    driver_id BIGINT REFERENCES drivers(id),
    origin_address VARCHAR(240) NOT NULL,
    destination_address VARCHAR(240) NOT NULL,
    origin_lat NUMERIC(10,6) NOT NULL,
    origin_lon NUMERIC(10,6) NOT NULL,
    destination_lat NUMERIC(10,6) NOT NULL,
    destination_lon NUMERIC(10,6) NOT NULL,
    start_time TIMESTAMPTZ,
    end_time TIMESTAMPTZ,
    planned_distance_km NUMERIC(10,2),
    actual_distance_km NUMERIC(10,2),
    planned_duration_minutes INTEGER,
    weather_summary VARCHAR(180),
    status VARCHAR(40) NOT NULL
);

CREATE TABLE maintenance_tasks (
    id BIGSERIAL PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    vehicle_id BIGINT NOT NULL REFERENCES vehicles(id),
    title VARCHAR(180) NOT NULL,
    due_at TIMESTAMPTZ,
    odometer_due NUMERIC(12,2),
    status VARCHAR(40) NOT NULL,
    cost NUMERIC(12,2),
    description VARCHAR(1000)
);

CREATE TABLE alerts (
    id BIGSERIAL PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    vehicle_id BIGINT REFERENCES vehicles(id),
    type VARCHAR(60) NOT NULL,
    severity VARCHAR(40) NOT NULL,
    message VARCHAR(400) NOT NULL,
    resolved_at TIMESTAMPTZ,
    resolved_by VARCHAR(160)
);

CREATE TABLE audit_logs (
    id BIGSERIAL PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    actor VARCHAR(160) NOT NULL,
    action VARCHAR(120) NOT NULL,
    details VARCHAR(1000)
);

CREATE INDEX idx_telemetry_vehicle_time ON telemetry_records(vehicle_id, recorded_at DESC);
CREATE INDEX idx_fuel_vehicle_time ON fuel_transactions(vehicle_id, transaction_time DESC);
CREATE INDEX idx_alerts_resolved ON alerts(resolved_at);
CREATE INDEX idx_vehicles_status ON vehicles(status);
