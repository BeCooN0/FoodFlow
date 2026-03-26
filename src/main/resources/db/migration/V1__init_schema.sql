CREATE TABLE restaurants (
                             id SERIAL PRIMARY KEY,
                             name VARCHAR(255) NOT NULL,
                             address VARCHAR(255),
                             lat DOUBLE PRECISION,
                             lon DOUBLE PRECISION,
                             tenant_id VARCHAR(50) NOT NULL
);

CREATE TABLE orders (
                        id SERIAL PRIMARY KEY,
                        user_id BIGINT NOT NULL,
                        restaurant_id BIGINT REFERENCES restaurants(id),
                        consumer_lat DOUBLE PRECISION,
                        consumer_lon DOUBLE PRECISION,
                        total_price DECIMAL(19, 2),
                        status VARCHAR(50),
                        idempotency_key VARCHAR(255) UNIQUE,
                        created_at TIMESTAMP WITHOUT TIME ZONE,
                        tenant_id VARCHAR(50) NOT NULL
);

CREATE TABLE dishes (
                        id SERIAL PRIMARY KEY,
                        name VARCHAR(255) NOT NULL,
                        price DECIMAL(19, 2),
                        restaurant_id BIGINT REFERENCES restaurants(id),
                        status VARCHAR(50),
                        tenant_id VARCHAR(50) NOT NULL
);