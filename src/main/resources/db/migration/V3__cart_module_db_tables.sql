CREATE TABLE carts
(
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id     BIGINT REFERENCES users (id) ON DELETE CASCADE,
    guest_token VARCHAR(64),
    status      VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    expires_at  TIMESTAMPTZ,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_cart_owner
        CHECK (
            (user_id IS NOT NULL AND guest_token IS NULL)
            OR (user_id IS NULL AND guest_token IS NOT NULL)
        ),
    CONSTRAINT chk_cart_status
        CHECK (status IN ('ACTIVE', 'CHECKED_OUT', 'ABANDONED', 'MERGED'))
);

CREATE UNIQUE INDEX uq_carts_active_user
    ON carts (user_id)
    WHERE status = 'ACTIVE' AND user_id IS NOT NULL;

CREATE UNIQUE INDEX uq_carts_active_guest
    ON carts (guest_token)
    WHERE status = 'ACTIVE' AND guest_token IS NOT NULL;

CREATE TABLE cart_items
(
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    cart_id            BIGINT NOT NULL REFERENCES carts (id) ON DELETE CASCADE,
    store_id           BIGINT NOT NULL REFERENCES stores (id),
    product_variant_id BIGINT NOT NULL,
    quantity           INT    NOT NULL,
    created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_cart_item_variant
        UNIQUE (cart_id, product_variant_id),
    CONSTRAINT chk_cart_item_qty
        CHECK (quantity > 0 AND quantity < 99),
    CONSTRAINT fk_cart_item_variant_store
        FOREIGN KEY (product_variant_id, store_id)
        REFERENCES product_variants (id, store_id)
);

CREATE INDEX idx_cart_items_cart ON cart_items (cart_id);
CREATE INDEX idx_cart_items_variant ON cart_items (product_variant_id);