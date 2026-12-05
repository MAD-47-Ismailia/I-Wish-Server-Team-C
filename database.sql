-- iWish (Team C) - database schema

-- Users table 
CREATE TABLE IF NOT EXISTS users (
    id        SERIAL PRIMARY KEY,
    full_name VARCHAR(50),
    email     VARCHAR(180),
    username  VARCHAR(50)
);

-- Products table
CREATE TABLE IF NOT EXISTS products (
    id    SERIAL PRIMARY KEY,
    name        VARCHAR(100),
    description TEXT,
    price       NUMERIC(10, 2)
);

CREATE TABLE IF NOT EXISTS wishlist (
    user_id    INTEGER REFERENCES users(id),
    product_id INTEGER REFERENCES products(id),
    PRIMARY KEY (user_id, product_id)
);