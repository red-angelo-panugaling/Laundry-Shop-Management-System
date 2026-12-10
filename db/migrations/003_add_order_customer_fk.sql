SELECT VERSION() AS mysql_version, DATABASE() AS target_schema;

SELECT COUNT(*) AS orphan_orders
FROM orders o
LEFT JOIN customers c ON c.id = o.customer_id
WHERE c.id IS NULL;

SELECT COUNT(*) AS existing_fk
FROM information_schema.TABLE_CONSTRAINTS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'orders'
  AND CONSTRAINT_NAME = 'fk_orders_customer_id'
  AND CONSTRAINT_TYPE = 'FOREIGN KEY';

SET @orphan_count = (
    SELECT COUNT(*)
    FROM orders o
    LEFT JOIN customers c ON c.id = o.customer_id
    WHERE c.id IS NULL
);
SET @fk_exists = (
    SELECT COUNT(*)
    FROM information_schema.TABLE_CONSTRAINTS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'orders'
      AND CONSTRAINT_NAME = 'fk_orders_customer_id'
      AND CONSTRAINT_TYPE = 'FOREIGN KEY'
);
SET @ddl = IF(@orphan_count = 0 AND @fk_exists = 0,
    'ALTER TABLE orders ADD CONSTRAINT fk_orders_customer_id FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT',
    'SELECT ''FK_NOT_ADDED_CHECK_PREFLIGHT'' AS result'
);
PREPARE migration_statement FROM @ddl;
EXECUTE migration_statement;
DEALLOCATE PREPARE migration_statement;

SELECT COUNT(*) AS fk_added
FROM information_schema.TABLE_CONSTRAINTS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'orders'
  AND CONSTRAINT_NAME = 'fk_orders_customer_id'
  AND CONSTRAINT_TYPE = 'FOREIGN KEY';
