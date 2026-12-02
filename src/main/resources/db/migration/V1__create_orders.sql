CREATE TABLE customer_order
(
    id           BIGSERIAL PRIMARY KEY,
    order_number VARCHAR(50)              NOT NULL UNIQUE,
    status       VARCHAR(20)              NOT NULL,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT chk_order_status CHECK (status IN ('NEW', 'PAID', 'SHIPPED', 'DELIVERED', 'CANCELLED'))
);

CREATE TABLE order_product
(
    id         BIGSERIAL PRIMARY KEY,
    order_id   BIGINT         NOT NULL REFERENCES customer_order (id) ON DELETE CASCADE,
    name       VARCHAR(255)   NOT NULL,
    quantity   INTEGER        NOT NULL,
    unit_price NUMERIC(12, 2) NOT NULL,
    CONSTRAINT chk_order_product_quantity CHECK (quantity > 0),
    CONSTRAINT chk_order_product_unit_price CHECK (unit_price >= 0)
);

CREATE INDEX idx_order_product_order_id ON order_product (order_id);
CREATE INDEX idx_customer_order_created_at ON customer_order (created_at DESC, id);
CREATE INDEX idx_customer_order_status_created_at ON customer_order (status, created_at DESC, id);

CREATE SEQUENCE order_number_seq;