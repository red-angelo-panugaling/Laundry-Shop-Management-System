SELECT VERSION() AS mysql_version, DATABASE() AS target_schema;

ALTER TABLE orders DROP FOREIGN KEY fk_orders_customer_id;

SELECT COUNT(*) AS fk_remaining
FROM information_schema.TABLE_CONSTRAINTS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'orders'
  AND CONSTRAINT_NAME = 'fk_orders_customer_id'
  AND CONSTRAINT_TYPE = 'FOREIGN KEY';
