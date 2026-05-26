-- M2.2: productos del catálogo.
-- price en NUMERIC (dinero, nunca float); CHECK de no-negativos; FK a categories.
CREATE TABLE products (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        VARCHAR(150)  NOT NULL,
    description TEXT,
    price       NUMERIC(12,2) NOT NULL CHECK (price >= 0),
    stock       INTEGER       NOT NULL DEFAULT 0 CHECK (stock >= 0),
    category_id BIGINT        NOT NULL REFERENCES categories(id),
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT now()
);

-- Postgres NO indexa las FK automáticamente; lo hacemos para los filtros por categoría.
CREATE INDEX idx_products_category_id ON products(category_id);
