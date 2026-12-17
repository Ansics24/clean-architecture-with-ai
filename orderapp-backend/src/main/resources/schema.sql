CREATE TABLE IF NOT EXISTS dish (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    price_cents INTEGER      NOT NULL CHECK (price_cents >= 0),
    drink       BOOLEAN      NOT NULL DEFAULT false
);

-- Added after the first version of the table; keeps existing databases working.
ALTER TABLE dish ADD COLUMN IF NOT EXISTS drink BOOLEAN NOT NULL DEFAULT false;

CREATE TABLE IF NOT EXISTS orders (
    id                BIGSERIAL PRIMARY KEY,
    placed_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    paid              BOOLEAN                  NOT NULL DEFAULT false,
    payment_reference VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS order_item (
    id               BIGSERIAL PRIMARY KEY,
    order_id         BIGINT       NOT NULL REFERENCES orders (id),
    dish_id          BIGINT       NOT NULL REFERENCES dish (id),
    dish_name        VARCHAR(100) NOT NULL,
    unit_price_cents INTEGER      NOT NULL CHECK (unit_price_cents >= 0),
    quantity         INTEGER      NOT NULL CHECK (quantity > 0),
    done             BOOLEAN      NOT NULL DEFAULT false
);
