CREATE TABLE inventories (
                             id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                             product_id          BIGINT UNSIGNED NOT NULL,
                             available_quantity  INT NOT NULL DEFAULT 0,
                             reserved_quantity   INT NOT NULL DEFAULT 0,
                             version             BIGINT NOT NULL DEFAULT 0,
                             created_at          DATETIME(6) NOT NULL,
                             updated_at          DATETIME(6) NOT NULL,
                             deleted             BOOLEAN NOT NULL DEFAULT FALSE,
                             PRIMARY KEY (id),
                             UNIQUE KEY uk_inventories_product_id (product_id),
                             KEY idx_inventories_deleted (deleted),
                             CONSTRAINT chk_inventories_available CHECK (available_quantity >= 0),
                             CONSTRAINT chk_inventories_reserved CHECK (reserved_quantity >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;