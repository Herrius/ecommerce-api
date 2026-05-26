-- M4.1: órdenes + items (con snapshot de nombre/precio) y control de concurrencia.

-- Optimistic locking en productos: la columna version permite a Hibernate detectar
-- escrituras concurrentes al descontar stock (dos órdenes a la vez) y evitar sobreventa.
ALTER TABLE products ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

CREATE TABLE orders (
    id         BIGINT        GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id    BIGINT        NOT NULL REFERENCES users(id),
    status     VARCHAR(20)   NOT NULL,
    total      NUMERIC(12,2) NOT NULL CHECK (total >= 0),
    created_at TIMESTAMPTZ   NOT NULL DEFAULT now()
);
CREATE INDEX idx_orders_user_id ON orders(user_id);

CREATE TABLE order_items (
    id           BIGINT  GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id     BIGINT  NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id   BIGINT  NOT NULL REFERENCES products(id),
    -- Snapshot: nombre y precio al momento de la compra (no cambian si el
    -- producto se edita o se borra del catálogo después).
    product_name VARCHAR(150)  NOT NULL,
    unit_price   NUMERIC(12,2) NOT NULL CHECK (unit_price >= 0),
    quantity     INTEGER       NOT NULL CHECK (quantity > 0)
);
CREATE INDEX idx_order_items_order_id ON order_items(order_id);
