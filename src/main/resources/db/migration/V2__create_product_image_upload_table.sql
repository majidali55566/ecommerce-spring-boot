CREATE TABLE product_image_uploads
(
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    store_id        BIGINT NOT NULL REFERENCES stores (id),
    object_key      VARCHAR(500) NOT NULL UNIQUE,
    original_name   VARCHAR(255) NOT NULL,
    content_type    VARCHAR(100) NOT NULL,
    file_size       BIGINT,
    status          VARCHAR(30) NOT NULL DEFAULT 'PENDING_UPLOAD',
    expires_at      TIMESTAMPTZ NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_product_image_upload_status
        CHECK (status IN (
            'PENDING_UPLOAD',
            'UPLOADED',
            'ATTACHED',
            'EXPIRED'
        )),

    CONSTRAINT chk_product_image_upload_size
        CHECK (file_size IS NULL OR file_size > 0)
);

CREATE INDEX idx_product_image_uploads_store_status
    ON product_image_uploads (store_id, status);