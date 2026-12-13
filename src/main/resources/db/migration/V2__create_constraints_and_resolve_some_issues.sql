ALTER TABLE products
        ADD CONSTRAINT up_products_id_store UNIQUE (id,store_id);

ALTER TABLE product_variants
        ADD CONSTRAINT fk_variant_product_store
        FOREIGN KEY (product_id,store_id) REFERENCES products(id,store_id);




CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_product_images_product ON product_images(product_id,display_order);
CREATE INDEX idx_variants_product ON product_variants(product_id);
CREATE INDEX idx_user_roles_role ON user_roles (role_id);