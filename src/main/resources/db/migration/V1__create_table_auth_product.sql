CREATE TABLE users
(
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name    VARCHAR(100) NOT NULL,
    last_name     VARCHAR(100),
    phone         VARCHAR(30),
    is_verified    BOOLEAN NOT NULL DEFAULT FALSE,

    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE roles
(
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE user_roles
(
    user_id BIGINT NOT NULL REFERENCES users (id),
    role_id BIGINT NOT NULL REFERENCES roles (id),
    PRIMARY KEY (user_id, role_id)
);
CREATE INDEX idx_user_roles_role ON user_roles (role_id);

CREATE TABLE otp_tokens
(
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id    BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    otp_code   VARCHAR(256) NOT NULL,
    expires_at TIMESTAMPTZ  NOT NULL,
    token_type VARCHAR(30)  NOT NULL,
    used_at    TIMESTAMPTZ,
    attempts INT NOT NULL DEFAULT 0,
    locked_until TIMESTAMPTZ,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

        CONSTRAINT chk_user_action_token_type
            CHECK (
                token_type IN ('EMAIL_VERIFICATION',
                               'PASSWORD_RESET')
                )
);

CREATE TABLE stores
(
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id         BIGINT        NOT NULL UNIQUE REFERENCES users (id),
    name            VARCHAR(200)  NOT NULL,
    business_email  VARCHAR(255),
    business_phone  VARCHAR(30),
    slug            VARCHAR(220)  NOT NULL UNIQUE,
    description     TEXT,
    logo_url        TEXT,
    status          VARCHAR(30)   NOT NULL DEFAULT 'PENDING',
    commission_rate NUMERIC(5, 2) NOT NULL DEFAULT 10.00,
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_store_status
        CHECK (status IN ('PENDING', 'ACTIVE', 'SUSPENDED', 'REJECTED')),

    CONSTRAINT chk_vendor_commission
        CHECK (commission_rate BETWEEN 0 AND 100)
);

CREATE TABLE categories
(
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    parent_id  BIGINT       REFERENCES categories (id) ON DELETE RESTRICT,
    name       VARCHAR(150) NOT NULL,
    slug       VARCHAR(180) NOT NULL UNIQUE,
    sort_order INT          NOT NULL DEFAULT 0,
    is_active  BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()

);

CREATE INDEX idx_categories_active_tree ON
    categories (parent_id, sort_order) WHERE is_active = TRUE;

CREATE TABLE products
(
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    store_id    BIGINT       NOT NULL REFERENCES stores (id),
    category_id BIGINT NOT NULL REFERENCES categories (id),
    name        VARCHAR(250) NOT NULL,
    slug        VARCHAR(280) NOT NULL,
    description TEXT,
    brand       VARCHAR(150),
    status      VARCHAR(30)  NOT NULL DEFAULT 'DRAFT' CHECK(status IN (
    'DRAFT',
       'ACTIVE',
       'INACTIVE',
       'ARCHIVED',
       'PENDING_REVIEW',
       'SUSPENDED',
       'REJECTED'
    )),
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    UNIQUE (store_id, slug),
    CONSTRAINT uq_products_id_store UNIQUE (id,store_id)
);
CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX ix_products_store_created_id
    ON products (store_id, created_at, id);


CREATE TABLE product_images
(
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id    BIGINT NOT NULL REFERENCES products (id),
    object_key     TEXT   NOT NULL UNIQUE,
    display_order INT    NOT NULL DEFAULT 0
);
CREATE INDEX idx_product_images_product ON product_images(product_id,display_order);


CREATE TABLE product_variants
(
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id       BIGINT         NOT NULL REFERENCES products (id),
    store_id         BIGINT         NOT NULL REFERENCES stores (id),
    sku              VARCHAR(100)   NOT NULL,
    price            NUMERIC(12, 2) NOT NULL,
    compare_at_price NUMERIC(12, 2),
    attributes       JSONB          NOT NULL DEFAULT '{}',
    status           VARCHAR(30)    NOT NULL DEFAULT 'ACTIVE',
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    UNIQUE (store_id,sku),
    CHECK (price >= 0),
    CHECK (compare_at_price IS NULL OR compare_at_price >= 0),
    CONSTRAINT chk_variant_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'ARCHIVED')),
    CONSTRAINT uq_variant_id_store UNIQUE(id,store_id),
    CONSTRAINT fk_variant_product_store
            FOREIGN KEY (product_id,store_id)
            REFERENCES products(id,store_id)
);
CREATE INDEX idx_variants_product ON product_variants(product_id);

